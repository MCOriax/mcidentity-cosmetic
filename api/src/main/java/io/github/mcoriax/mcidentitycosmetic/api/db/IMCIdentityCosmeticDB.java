package io.github.mcoriax.mcidentitycosmetic.api.db;

import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The persistence contract every storage backend implements.
 *
 * <p>Five backends satisfy it: SQLite, MySQL, PostgreSQL, MongoDB and the
 * MCIdentity central REST server. Callers never see which one is configured.</p>
 *
 * <p>A read that fails gives {@link Cosmetics#NONE} and a write that fails
 * completes normally; both are logged. Only {@link #initializeSchema()} reports
 * its failure.</p>
 */
public interface IMCIdentityCosmeticDB {

    /**
     * Reads the cosmetics of a player.
     * @param playerUuid The player's UUID.
     * @return A future with the cosmetics, never a null value.
     */
    CompletableFuture<Cosmetics> getCosmetics(UUID playerUuid);

    /**
     * Saves the skin and leaves the aura as it is. There is no combined write, so one can never clear the other.
     * @param playerUuid The player's UUID.
     * @param skin The Base64 head texture, or null to clear it.
     * @return A future that completes when the write ran.
     */
    CompletableFuture<Void> saveSkin(UUID playerUuid, String skin);

    /**
     * Saves the aura and leaves the skin as it is.
     * @param playerUuid The player's UUID.
     * @param aura The aura code, or null to clear it.
     * @return A future that completes when the write ran.
     */
    CompletableFuture<Void> saveAura(UUID playerUuid, String aura);

    /**
     * Creates this plugin's table if it does not exist.
     *
     * <p>Idempotent: re-run on every start. Completes exceptionally on failure
     * so the caller can retry rather than run against a missing schema.</p>
     * @return A future that completes when the schema is ready.
     */
    CompletableFuture<Void> initializeSchema();

    /**
     * Waits a limited time for the operations already started, then releases the
     * backend's connections and worker threads.
     */
    void shutdown();
}
