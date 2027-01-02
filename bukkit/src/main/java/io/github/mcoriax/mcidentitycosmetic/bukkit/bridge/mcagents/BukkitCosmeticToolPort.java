package io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import io.github.mcoriax.mcidentitycosmetic.common.CosmeticValues;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.tools.CosmeticToolPort;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;

/**
 * Implements the tools' {@link CosmeticToolPort} against the running plugin.
 *
 * <p>MCAgents may run a tool on any thread, so nothing here touches a player's
 * state: the online check is a UUID lookup, the loaded check is MCIdentity's
 * RAM session cache read by UUID, and the cosmetics come from the storage
 * provider's asynchronous API. No future is joined.</p>
 */
public final class BukkitCosmeticToolPort implements CosmeticToolPort {

    private final Plugin plugin;
    private final BooleanSupplier storageReady;
    private final MCIdentityCosmeticService service;
    private final MCIdentityCosmeticProvider provider;

    /**
     * @param plugin       This plugin, checked for being enabled on each call.
     * @param storageReady Whether the storage has connected, asked on each call.
     * @param service      The runtime facade the commands and the GUI also use.
     * @param provider     The API of this plugin.
     */
    public BukkitCosmeticToolPort(Plugin plugin, BooleanSupplier storageReady,
                                  MCIdentityCosmeticService service, MCIdentityCosmeticProvider provider) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.storageReady = Objects.requireNonNull(storageReady, "storageReady");
        this.service = Objects.requireNonNull(service, "service");
        this.provider = Objects.requireNonNull(provider, "provider");
    }

    @Override
    public boolean isOnlinePlayer(UUID playerUuid) {
        return plugin.isEnabled() && plugin.getServer().getPlayer(playerUuid) != null;
    }

    @Override
    public boolean isLoaded(UUID playerUuid) {
        return service.isLoaded(playerUuid);
    }

    @Override
    public Optional<UUID> findOnline(String nameOrUuid) {
        Player player = plugin.getServer().getPlayerExact(nameOrUuid);
        if (player == null) {
            try {
                player = plugin.getServer().getPlayer(UUID.fromString(nameOrUuid));
            } catch (IllegalArgumentException e) {
                return Optional.empty();
            }
        }
        return Optional.ofNullable(player).map(Player::getUniqueId);
    }

    @Override
    public CompletableFuture<String> change(UUID playerUuid, boolean skin, String value) {
        Player player = plugin.getServer().getPlayer(playerUuid);
        if (player == null || !storageReady.getAsBoolean()) {
            return CompletableFuture.completedFuture("Error: that player is not online, or storage is not ready.");
        }
        String field = skin ? "skin" : "aura";
        String checked;
        try {
            checked = value == null ? null : skin ? CosmeticValues.skin(value) : CosmeticValues.aura(value);
        } catch (IllegalArgumentException e) {
            return CompletableFuture.completedFuture("Error: " + e.getMessage());
        }
        return service.saveFromAnyThread(player, skin, checked).thenApply(outcome -> switch (outcome) {
            case SAVED -> (checked == null ? "Cleared the " : "Set the ") + field + " of " + player.getName() + ".";
            case REFUSED -> "Error: the change was refused, or the character is still loading.";
            case CHANGE_PENDING -> "Error: the last change is still being saved. Try again in a moment.";
            case STORAGE_FAILED -> "Error: the " + field + " could not be saved.";
        });
    }

    @Override
    public CompletableFuture<Cosmetics> cosmetics(UUID playerUuid) {
        if (!plugin.isEnabled() || !storageReady.getAsBoolean()) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("MCIdentityCosmetic storage is not ready"));
        }
        return provider.getCosmetics(playerUuid);
    }
}
