package io.github.mcoriax.mcidentitycosmetic.common.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import org.bson.Document;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * MongoDB implementation of the cosmetic persistence contract.
 *
 * <p>One document per identity, holding the two independent fields. Each save
 * sets a single field, so changing a skin never clears an aura — the same
 * guarantee the SQL backends get from their single-column upsert.</p>
 *
 * <p>Failure semantics mirror the SQL backends: reads resolve to
 * {@link Cosmetics#NONE} and writes complete normally after logging, while
 * {@link #initializeSchema()} completes exceptionally.</p>
 */
public class MongoDB implements IMCIdentityCosmeticDB {

    /**
     * The collection holding one document per identity.
     */
    private static final String COSMETICS = "identity_equipped_cosmetics";

    /**
     * Logger for driver and command failures.
     */
    private static final Logger LOGGER = Logger.getLogger(MongoDB.class.getName());

    /**
     * The client owning the connection pool, or null when a database handle was
     * injected directly for tests.
     */
    private final MongoClient mongoClient;

    /**
     * The database holding this plugin's collection.
     */
    private final MongoDatabase database;

    /**
     * Dedicated executor running every database operation off the game thread.
     */
    private final ExecutorService executor;

    /**
     * Creates a MongoDB backend for the given connection string.
     * @param uri The MongoDB connection URI.
     * @param dbName The database name.
     */
    public MongoDB(String uri, String dbName) {
        this.mongoClient = MongoClients.create(uri);
        this.database = this.mongoClient.getDatabase(dbName);
        this.executor = createExecutor();
    }

    /**
     * Creates a backend around an existing database handle, used by tests.
     * @param database The database handle.
     */
    protected MongoDB(MongoDatabase database) {
        this.mongoClient = null;
        this.database = database;
        this.executor = createExecutor();
    }

    /**
     * Builds the daemon worker pool shared by every operation.
     * @return The executor service.
     */
    private static ExecutorService createExecutor() {
        AtomicInteger counter = new AtomicInteger(1);
        return Executors.newFixedThreadPool(4, runnable -> {
            Thread thread = new Thread(runnable, "MCIdentityCosmetic-MongoDB-" + counter.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        // The collection is keyed by _id, which Mongo indexes already, so there
        // is nothing to create. The call still round-trips to the server so a
        // misconfigured connection is reported at startup rather than on the
        // first player interaction.
        return CompletableFuture.runAsync(
                () -> database.runCommand(new Document("ping", 1)), executor);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Cosmetics> getCosmetics(UUID identityUuid) {
        return supplyAsync(Cosmetics.NONE, () -> {
            Document doc = database.getCollection(COSMETICS)
                    .find(Filters.eq("_id", identityUuid.toString())).first();
            if (doc == null) {
                return Cosmetics.NONE;
            }
            return new Cosmetics(doc.getString("skin"), doc.getString("aura"));
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveSkin(UUID identityUuid, String skin) {
        return saveField(identityUuid, "skin", skin);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveAura(UUID identityUuid, String aura) {
        return saveField(identityUuid, "aura", aura);
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        executor.shutdown();
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    // --- Internal helpers ---

    /**
     * Sets one field, leaving the other untouched.
     * @param identityUuid The identity UUID.
     * @param field The field name.
     * @param value The new value, or null to clear.
     * @return A future that completes when saved.
     */
    private CompletableFuture<Void> saveField(UUID identityUuid, String field, String value) {
        return runAsync(() -> database.getCollection(COSMETICS).updateOne(
                Filters.eq("_id", identityUuid.toString()),
                value == null ? Updates.unset(field) : Updates.set(field, value),
                new UpdateOptions().upsert(true)));
    }

    /**
     * Runs a write asynchronously, logging any driver failure without failing
     * the returned future.
     * @param action The action to run.
     * @return A future that completes once the write finishes.
     */
    private CompletableFuture<Void> runAsync(Runnable action) {
        return CompletableFuture.runAsync(() -> {
            try {
                action.run();
            } catch (RuntimeException e) {
                LOGGER.log(Level.WARNING, "Cosmetic database write failed", e);
            }
        }, executor);
    }

    /**
     * Supplies a read asynchronously, returning a fallback on failure.
     * @param fallback The value to return if the read fails.
     * @param action The action producing the result.
     * @param <T> The result type.
     * @return A future completing with the result, or the fallback on failure.
     */
    @SuppressWarnings("unchecked")
    private <T> CompletableFuture<T> supplyAsync(Object fallback, Supplier<T> action) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return action.get();
            } catch (RuntimeException e) {
                LOGGER.log(Level.WARNING, "Cosmetic database read failed", e);
                return (T) fallback;
            }
        }, executor);
    }
}
