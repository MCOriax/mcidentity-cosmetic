package io.github.mcoriax.mcidentitycosmetic.api;

import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The public API other plugins compile against.
 *
 * <p>Every method takes the player's own UUID: since MCIdentity 5.0.0 a player
 * has one character and their cosmetics belong to it.</p>
 *
 * <p>The skin and the aura are saved through separate methods on purpose:
 * changing one must never clear the other, and a combined write would make that
 * mistake easy to introduce.</p>
 */
public interface CosmeticProvider {

    /**
     * Retrieves the cosmetics a player wears.
     * @param playerUuid The UUID of the player.
     * @return A future containing the cosmetics, never null.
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
}
