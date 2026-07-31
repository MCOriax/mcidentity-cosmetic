package io.github.mcoriax.mcidentitycosmetic.common;

import io.github.mcoriax.mcidentitycosmetic.api.CosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The facade every caller goes through, and the singleton integrating plugins
 * resolve.
 *
 * <p>It delegates to whichever backend the server configured, so nothing above
 * it ever sees SQL, Mongo, or HTTP.</p>
 *
 * <p>Every method takes an <strong>identity</strong> UUID. There is deliberately
 * no player-keyed overload: cosmetics belong to identities, and offering a
 * convenience method keyed by player would make the most damaging mistake in
 * this plugin the easiest one to write.</p>
 */
public class MCIdentityCosmeticProvider implements CosmeticProvider {

    /**
     * The singleton instance, published for integrating plugins.
     */
    public static MCIdentityCosmeticProvider instance;

    /**
     * The configured storage backend.
     */
    private final IMCIdentityCosmeticDB database;

    /**
     * Creates the provider and publishes it as the singleton.
     * @param database The configured storage backend.
     */
    public MCIdentityCosmeticProvider(IMCIdentityCosmeticDB database) {
        this.database = Objects.requireNonNull(database, "database");
        instance = this;
    }

    /**
     * Whether a provider with a backend has been created.
     * @return True once the plugin has wired its storage.
     */
    public static boolean hasDatabase() {
        return instance != null && instance.database != null;
    }

    /**
     * @return The configured storage backend.
     */
    public IMCIdentityCosmeticDB getDatabase() {
        return database;
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Cosmetics> getCosmetics(UUID identityUuid) {
        return database.getCosmetics(identityUuid);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveSkin(UUID identityUuid, String skin) {
        return database.saveSkin(identityUuid, skin);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveAura(UUID identityUuid, String aura) {
        return database.saveAura(identityUuid, aura);
    }

    /**
     * Releases the backend's resources.
     */
    public void shutdown() {
        database.shutdown();
    }
}
