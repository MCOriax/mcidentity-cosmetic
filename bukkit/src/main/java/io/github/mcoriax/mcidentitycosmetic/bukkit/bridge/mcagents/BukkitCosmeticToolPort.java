package io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentitycosmetic.api.model.ActiveProfession;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import io.github.mcoriax.mcidentitycosmetic.bukkit.AbstractMCIdentityCosmeticPlugin;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.tools.CosmeticToolPort;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Implements the tools' {@link CosmeticToolPort} against the running plugin.
 *
 * <p>MCAgents may run a tool on any thread, so nothing here touches a player's
 * state: the online check is a UUID lookup, the worn profession is MCIdentity's
 * RAM session cache read by UUID, and the cosmetics come from the storage
 * provider's asynchronous API. No future is joined.</p>
 */
public final class BukkitCosmeticToolPort implements CosmeticToolPort {

    private final AbstractMCIdentityCosmeticPlugin plugin;
    private final MCIdentityCosmeticService service;

    /**
     * @param plugin  This plugin, checked for being enabled and storage-ready on each call.
     * @param service The runtime facade the commands and the GUI also use.
     */
    public BukkitCosmeticToolPort(AbstractMCIdentityCosmeticPlugin plugin, MCIdentityCosmeticService service) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public boolean isOnlinePlayer(UUID playerUuid) {
        return playerUuid != null && plugin.isEnabled() && plugin.getServer().getPlayer(playerUuid) != null;
    }

    @Override
    public Optional<ActiveProfession> activeProfession(UUID playerUuid) {
        if (playerUuid == null || !plugin.isEnabled()) {
            return Optional.empty();
        }
        // The service only reads the player's UUID, which is safe off the
        // owning thread; the player itself comes from MCIdentity's cache.
        Player player = plugin.getServer().getPlayer(playerUuid);
        return service.activeProfession(player);
    }

    @Override
    public CompletableFuture<Cosmetics> cosmetics(UUID playerUuid) {
        if (!plugin.isEnabled() || !plugin.isStorageInitialized()) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("MCIdentityCosmetic storage is not ready"));
        }
        return service.provider().getCosmetics(playerUuid);
    }
}
