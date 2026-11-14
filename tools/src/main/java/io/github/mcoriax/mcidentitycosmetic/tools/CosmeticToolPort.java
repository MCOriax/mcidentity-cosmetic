package io.github.mcoriax.mcidentitycosmetic.tools;

import io.github.mcoriax.mcidentitycosmetic.api.model.ActiveProfession;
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
     * The player the player is currently wearing.
     *
     * <p>Empty means "show nothing": the tools never fall back to a
     * player-keyed lookup.</p>
     *
     * @param playerUuid The player UUID.
     * @return The worn profession, or empty when there is none.
     */
    Optional<ActiveProfession> activeProfession(UUID playerUuid);

    /**
     * The cosmetics a player wears, read asynchronously from storage.
     *
     * @param playerUuid The player UUID, never a player UUID.
     * @return A future holding the cosmetics; it completes exceptionally when
     *         storage cannot be read.
     */
    CompletableFuture<Cosmetics> cosmetics(UUID playerUuid);
}
