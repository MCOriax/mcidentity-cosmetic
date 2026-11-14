package io.github.mcoriax.mcidentitycosmetic.api.db;

import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The persistence contract every storage backend implements.
 *
 * <p>Five backends satisfy it — SQLite, MySQL, PostgreSQL, MongoDB, and the
 * MCIdentity central REST server — so callers never see which one is
 * configured.</p>
 *
 * <p>Every operation is keyed by an <strong>identity</strong> UUID, never a
 * player UUID. A player wearing a different identity has a different appearance,
 * and the signature is where that distinction is enforced.</p>
 *
 * <p>The skin and the aura are saved through separate methods on purpose:
 * changing one must never clear the other, and a combined write would make that
 * mistake easy to introduce.</p>
 */
public interface IMCIdentityCosmeticDB {

    /**
     * Creates this plugin's table if it does not exist.
     *
     * <p>Idempotent: re-run on every start. Completes exceptionally on failure
     * so the caller can retry rather than run against a missing schema.</p>
     * @return A future that completes when the schema is ready.
     */
    CompletableFuture<Void> initializeSchema();

    /**
     * Retrieves the cosmetics a player wears.
     * @param playerUuid The UUID of the player.
     * @return A future containing the cosmetics, or
     *         {@link Cosmetics#NONE} when the player wears none.
     */
    CompletableFuture<Cosmetics> getCosmetics(UUID playerUuid);

    /**
     * Saves the skin, leaving the aura untouched.
     * @param playerUuid The UUID of the player.
     * @param skin The Base64 head texture, or null to clear it.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> saveSkin(UUID playerUuid, String skin);

    /**
     * Saves the aura, leaving the skin untouched.
     * @param playerUuid The UUID of the player.
     * @param aura The aura system code, or null to clear it.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> saveAura(UUID playerUuid, String aura);

    /**
     * Releases the backend's connections and worker threads.
     */
    void shutdown();
}
