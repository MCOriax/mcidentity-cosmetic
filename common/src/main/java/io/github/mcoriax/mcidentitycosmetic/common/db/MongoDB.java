package io.github.mcoriax.mcidentitycosmetic.common.db;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import io.github.mcoriax.mcidentity.common.db.DatabaseWorker;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import org.bson.Document;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * MongoDB implementation of the cosmetic persistence contract.
 *
 * <p>One document per player, holding the two independent fields. Each save
 * sets a single field, so changing a skin never clears an aura — the same
 * guarantee the SQL backends get from their single-column upsert.</p>
 *
 * <p>Failure semantics mirror the SQL backends: reads resolve to
 * {@link Cosmetics#NONE}, and writes and {@link #initializeSchema()} complete
 * exceptionally.</p>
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
     * Dedicated worker pool running every database operation off the game thread.
     */
    private final DatabaseWorker worker;

    /**
     * Creates a MongoDB backend for the given connection string.
     * @param uri The MongoDB connection URI.
     * @param dbName The database name.
     */
    public MongoDB(String uri, String dbName) {
        // A connection that stopped answering must not hold a worker thread. The URI may set its own limit.
        this(MongoClients.create(MongoClientSettings.builder()
                .applyToSocketSettings(socket -> socket.readTimeout(30, TimeUnit.SECONDS))
                .applyConnectionString(new ConnectionString(uri)).build()), dbName);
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
        this.worker = new DatabaseWorker(4, "MCIdentityCosmetic-MongoDB",
                Logger.getLogger(MongoDB.class.getName()), RuntimeException.class);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        // The collection is keyed by _id, which Mongo indexes already, so there
        // is nothing to create. The call still round-trips to the server so a
        // misconfigured connection is reported at startup rather than on the
        // first player interaction.
        return worker.writeOrThrow(() -> database.runCommand(new Document("ping", 1)),
                "Failed to reach MongoDB");
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Cosmetics> getCosmetics(UUID playerUuid) {
        return worker.read(Cosmetics.NONE, () -> {
            Document doc = collection().find(Filters.eq("_id", playerUuid.toString())).first();
            if (doc == null) {
                return Cosmetics.NONE;
            }
            return new Cosmetics(doc.getString(CosmeticSchema.SKIN), doc.getString(CosmeticSchema.AURA));
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveSkin(UUID playerUuid, String skin) {
        return saveField(playerUuid, CosmeticSchema.SKIN, skin);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveAura(UUID playerUuid, String aura) {
        return saveField(playerUuid, CosmeticSchema.AURA, aura);
    }

    /** Waits for the operations already queued, then closes the connections. */
    @Override
    public void shutdown() {
        worker.shutdown();
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    // --- Internal helpers ---

    /**
     * Sets one field, leaving the other untouched.
     * @param playerUuid The player's UUID.
     * @param field The field name.
     * @param value The new value, or null to clear.
     * @return A future that completes when saved.
     */
    private CompletableFuture<Void> saveField(UUID playerUuid, String field, String value) {
        return worker.writeOrThrow(() -> collection().updateOne(
                Filters.eq("_id", playerUuid.toString()),
                value == null ? Updates.unset(field) : Updates.set(field, value),
                new UpdateOptions().upsert(true)), "The cosmetic could not be saved");
    }

    /**
     * The collection holding one document per player.
     * @return The collection.
     */
    private MongoCollection<Document> collection() {
        return database.getCollection(CosmeticSchema.TABLE);
    }
}
