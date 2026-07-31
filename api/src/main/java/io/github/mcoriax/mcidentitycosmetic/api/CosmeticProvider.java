package io.github.mcoriax.mcidentitycosmetic.api;

import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The public API other plugins compile against.
 *
 * <p>Every method takes an <strong>identity</strong> UUID, never a player UUID.
 * To answer a question about a player, resolve their active identity through
 * MCIdentity first and then ask about that identity.</p>
 */
public interface CosmeticProvider {

    /**
     * Retrieves the cosmetics an identity wears.
     * @param identityUuid The UUID of the identity.
     * @return A future containing the cosmetics, never null.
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
}
