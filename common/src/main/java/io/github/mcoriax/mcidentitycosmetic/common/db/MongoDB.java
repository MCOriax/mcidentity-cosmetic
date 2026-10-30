package io.github.mcoriax.mcidentitycosmetic.common.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import org.bson.Document;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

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
    private final DatabaseExecutor executor;

    /**
     * Creates a MongoDB backend for the given connection string.
     * @param uri The MongoDB connection URI.
     * @param dbName The database name.
     */
    public MongoDB(String uri, String dbName) {
        this(MongoClients.create(uri), dbName);
    }

    /**
     * Creates a backend around an existing database handle, used by tests.
     * @param database The database handle.
     */
    protected MongoDB(MongoDatabase database) {
        this(null, database);
    }

    /**
     * Opens the named database on a client this backend owns.
     * @param client The client.
     * @param dbName The database name.
     */
    private MongoDB(MongoClient client, String dbName) {
        this(client, client.getDatabase(dbName));
    }

    /**
     * @param client The owned client, or null when the handle was injected.
     * @param database The database handle.
     */
    private MongoDB(MongoClient client, MongoDatabase database) {
        this.mongoClient = client;
        this.database = database;
        this.executor = new DatabaseExecutor(4, "MCIdentityCosmetic-MongoDB", RuntimeException.class);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        // The collection is keyed by _id, which Mongo indexes already, so there
        // is nothing to create. The call still round-trips to the server so a
        // misconfigured connection is reported at startup rather than on the
        // first player interaction. A failure reaches the caller unwrapped.
        return executor.runUnhandled(() -> database.runCommand(new Document("ping", 1)));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Cosmetics> getCosmetics(UUID identityUuid) {
        return executor.read(Cosmetics.NONE, () -> {
            Document doc = collection().find(Filters.eq("_id", identityUuid.toString())).first();
            if (doc == null) {
                return Cosmetics.NONE;
            }
            return new Cosmetics(doc.getString(CosmeticSchema.SKIN), doc.getString(CosmeticSchema.AURA));
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveSkin(UUID identityUuid, String skin) {
        return saveField(identityUuid, CosmeticSchema.SKIN, skin);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveAura(UUID identityUuid, String aura) {
        return saveField(identityUuid, CosmeticSchema.AURA, aura);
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
        return executor.run(() -> {
            collection().updateOne(
                    Filters.eq("_id", identityUuid.toString()),
                    value == null ? Updates.unset(field) : Updates.set(field, value),
                    new UpdateOptions().upsert(true));
            return null;
        });
    }

    /**
     * The collection holding one document per identity.
     * @return The collection.
     */
    private MongoCollection<Document> collection() {
        return database.getCollection(CosmeticSchema.TABLE);
    }
}
