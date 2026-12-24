package io.github.mcoriax.mcidentitycosmetic.common;

import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The whole API of MCIdentityCosmetic. Get it from Bukkit's services manager
 * under this class.
 *
 * <p>A player wears one skin and one aura, keyed by their player UUID. They stay
 * the same whichever profession the player wears. An aura is only a stored code:
 * MCIdentityCosmetic draws nothing for it.</p>
 *
 * <p>Every function may be called on any thread and none blocks. A future
 * completes on a storage thread, so go back to the player's thread before you use
 * the server API. When storage fails, a warning is logged: a read then gives
 * {@link Cosmetics#NONE} and a write still completes.</p>
 *
 * <p>These functions check no permission and no worn profession, and fire no
 * event. Only the {@code /cosmetic} command does.</p>
 */
public class MCIdentityCosmeticProvider {

    private final IMCIdentityCosmeticDB database;

    /**
     * Creates the provider over a storage backend. Only MCIdentityCosmetic does this.
     * @param database The storage backend.
     */
    public MCIdentityCosmeticProvider(IMCIdentityCosmeticDB database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    /**
     * Reads the skin and aura a player wears from storage, online or not.
     * @param playerUuid The player's UUID, not null.
     * @return A future with the cosmetics, {@link Cosmetics#NONE} when nothing is stored. Never a null value.
     * @throws NullPointerException When {@code playerUuid} is null.
     */
    public CompletableFuture<Cosmetics> getCosmetics(UUID playerUuid) {
        return database.getCosmetics(Objects.requireNonNull(playerUuid, "playerUuid"));
    }

    /**
     * Stores the skin of a player and leaves the aura as it is.
     * @param playerUuid The player's UUID, not null.
     * @param skin The Base64 head texture, or null to clear it. A blank text reads back as null.
     * @return A future that completes once the write ran.
     * @throws NullPointerException When {@code playerUuid} is null.
     */
    public CompletableFuture<Void> saveSkin(UUID playerUuid, String skin) {
        return database.saveSkin(Objects.requireNonNull(playerUuid, "playerUuid"), skin);
    }

    /**
     * Stores the aura of a player and leaves the skin as it is.
     * @param playerUuid The player's UUID, not null.
     * @param aura The aura code, or null to clear it. Any text is stored, at most 255 characters
     *             (MySQL and PostgreSQL reject more). A blank text reads back as null.
     * @return A future that completes once the write ran.
     * @throws NullPointerException When {@code playerUuid} is null.
     */
    public CompletableFuture<Void> saveAura(UUID playerUuid, String aura) {
        return database.saveAura(Objects.requireNonNull(playerUuid, "playerUuid"), aura);
    }
}
