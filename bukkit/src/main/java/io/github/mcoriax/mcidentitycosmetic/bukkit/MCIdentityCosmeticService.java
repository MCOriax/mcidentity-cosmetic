package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.bukkit.event.MCIdentityCosmeticSetEvent;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * The runtime facade every listener and command goes through.
 *
 * <p>It pairs the storage provider with the worn profession lookup: callers
 * pass a {@link Player}, and every cosmetic is keyed by that player's own
 * UUID.</p>
 */
public final class MCIdentityCosmeticService {

    /**
     * Sends this plugin's chat messages.
     */
    public static final Messages MESSAGES = Messages.of(ChatColor.LIGHT_PURPLE, "Cosmetic");

    private final Plugin plugin;
    private final PlatformScheduler scheduler;
    private final MCIdentityProvider identity;
    private final MCIdentityCosmeticProvider provider;

    /**
     * @param plugin         The owning plugin, used to fire events.
     * @param scheduler      Runs work on the thread that owns a player.
     * @param provider       The storage facade.
     */
    public MCIdentityCosmeticService(Plugin plugin, PlatformScheduler scheduler,
                                     MCIdentityProvider identity, MCIdentityCosmeticProvider provider) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.identity = Objects.requireNonNull(identity, "identity");
        this.provider = Objects.requireNonNull(provider, "provider");
    }

    /**
     * Reads what the player wears, then hands it to
     * {@code onPlayerThread} on the thread that owns the player.
     *
     * @param player The player.
     * @param noProfessionMessage The error shown, and nothing read, when the
     *                            player wears no profession.
     * @param onPlayerThread Receives the player's cosmetics.
     */
    public void withActiveCosmetics(Player player, String noProfessionMessage, Consumer<Cosmetics> onPlayerThread) {
        UUID playerUuid = player.getUniqueId();
        if (wornProfession(playerUuid).isEmpty()) {
            MESSAGES.error(player, noProfessionMessage);
            return;
        }
        provider.getCosmetics(playerUuid).thenAccept(cosmetics ->
                scheduler.runForEntity(player, () -> onPlayerThread.accept(cosmetics)));
    }

    /**
     * Reads the profession a player wears from MCIdentity's memory, on any thread.
     *
     * <p>Empty means "show nothing and save nothing": the player is offline or
     * MCIdentity has not loaded them yet.</p>
     *
     * @param playerUuid The player's UUID.
     * @return The worn profession's code, or empty when there is none.
     */
    public Optional<String> wornProfession(UUID playerUuid) {
        return identity.getActiveProfession(playerUuid);
    }

    /**
     * Saves the player's skin.
     *
     * <p>The aura is left untouched.</p>
     *
     * @param player The player performing the change.
     * @param skin   The Base64 head texture, or null to clear it.
     * @return A future completing with true when the change was saved.
     */
    public CompletableFuture<Boolean> saveSkin(Player player, String skin) {
        return save(player, MCIdentityCosmeticSetEvent.Kind.SKIN, skin);
    }

    /**
     * Saves the player's aura.
     *
     * <p>The skin is left untouched.</p>
     *
     * @param player The player performing the change.
     * @param aura   The aura system code, or null to clear it.
     * @return A future completing with true when the change was saved.
     */
    public CompletableFuture<Boolean> saveAura(Player player, String aura) {
        return save(player, MCIdentityCosmeticSetEvent.Kind.AURA, aura);
    }

    /**
     * Fires the event and applies one field change.
     * @param player The player performing the change.
     * @param kind Which field is changing.
     * @param value The new value, or null to clear.
     * @return A future completing with true when the change was saved.
     */
    private CompletableFuture<Boolean> save(Player player,
                                            MCIdentityCosmeticSetEvent.Kind kind, String value) {
        UUID playerUuid = player.getUniqueId();
        if (wornProfession(playerUuid).isEmpty()) {
            return CompletableFuture.completedFuture(false);
        }

        MCIdentityCosmeticSetEvent event =
                new MCIdentityCosmeticSetEvent(player, playerUuid, kind, value);
        plugin.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return CompletableFuture.completedFuture(false);
        }

        CompletableFuture<Void> write = kind == MCIdentityCosmeticSetEvent.Kind.SKIN
                ? provider.saveSkin(playerUuid, value)
                : provider.saveAura(playerUuid, value);
        return write.thenApply(ignored -> true);
    }
}
