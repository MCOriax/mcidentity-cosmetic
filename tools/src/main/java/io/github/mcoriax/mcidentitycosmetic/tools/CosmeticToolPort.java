package io.github.mcoriax.mcidentitycosmetic.tools;

import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * What the cosmetic tools need from the running plugin, as plain data.
 *
 * <p>The bukkit module implements this against the live server, so the tools
 * stay pure Java and can be tested without one. Every method may be called from
 * any thread: implementations must not touch a player entity, and must keep
 * storage work asynchronous.</p>
 */
public interface CosmeticToolPort {

    /**
     * Whether a player with this UUID is online right now.
     *
     * @param playerUuid The player UUID.
     * @return True when the player is online.
     */
    boolean isOnlinePlayer(UUID playerUuid);

    /**
     * The profession a player wears.
     *
     * @param playerUuid The player UUID.
     * @return The profession's code, or empty when there is none to show.
     */
    Optional<String> wornProfession(UUID playerUuid);

    /**
     * The cosmetics a player wears, read asynchronously from storage.
     *
     * @param playerUuid The player UUID.
     * @return A future holding the cosmetics; it completes exceptionally when
     *         storage cannot be read.
     */
    CompletableFuture<Cosmetics> cosmetics(UUID playerUuid);
}
