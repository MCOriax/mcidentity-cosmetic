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
     * Retrieves the cosmetics an identity wears.
     * @param identityUuid The UUID of the identity.
     * @return A future containing the cosmetics, or
     *         {@link Cosmetics#NONE} when the identity wears none.
     */
    CompletableFuture<Cosmetics> getCosmetics(UUID identityUuid);

    /**
     * Saves the skin, leaving the aura untouched.
     * @param identityUuid The UUID of the identity.
     * @param skin The Base64 head texture, or null to clear it.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> saveSkin(UUID identityUuid, String skin);

    /**
     * Saves the aura, leaving the skin untouched.
     * @param identityUuid The UUID of the identity.
     * @param aura The aura system code, or null to clear it.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> saveAura(UUID identityUuid, String aura);

    /**
     * Releases the backend's connections and worker threads.
     */
    void shutdown();
}
