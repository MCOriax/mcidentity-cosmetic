package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.bukkit.event.MCIdentityCosmeticSetEvent;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The runtime facade every listener and command goes through.
 *
 * <p>It pairs the storage provider with the core session check: callers
 * pass a {@link Player}, and every cosmetic is keyed by that player's own
 * UUID.</p>
 */
public final class MCIdentityCosmeticService {

    /**
     * Sends this plugin's chat messages.
     */
    public static final Messages MESSAGES = Messages.of(ChatColor.LIGHT_PURPLE, "Cosmetic");

    private static final Logger LOGGER = Logger.getLogger(MCIdentityCosmeticService.class.getName());

    private final Plugin plugin;
    private final PlatformScheduler scheduler;
    private final MCIdentityProvider identity;
    private final MCIdentityCosmeticProvider provider;

    private static final String NOT_LOADED = "Your character is still loading. Try again in a moment.";

    /** Players whose change is on its way to storage, so two changes keep their order. */
    private final Set<UUID> saving = ConcurrentHashMap.newKeySet();

    /** Tells a player what was done to their cosmetics. */
    private final PlayerAlerts alerts;

    /**
     * @param plugin         The owning plugin, used to fire events.
     * @param scheduler      Runs work on the thread that owns a player.
     * @param provider       The storage facade.
     * @param alerts    Tells a player what was done to their cosmetics.
     */
    public MCIdentityCosmeticService(Plugin plugin, PlatformScheduler scheduler,
                                     MCIdentityProvider identity, MCIdentityCosmeticProvider provider,
                                     PlayerAlerts alerts) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.identity = Objects.requireNonNull(identity, "identity");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.alerts = Objects.requireNonNull(alerts, "alerts");
    }

    /**
     * Reads what the player wears, then hands it to
     * {@code onPlayerThread} on the thread that owns the player. A player
     * MCIdentity has not loaded gets an error, and nothing is read.
     *
     * @param player The player.
     * @param onPlayerThread Receives the player's cosmetics.
     */
    public void withActiveCosmetics(Player player, Consumer<Cosmetics> onPlayerThread) {
        UUID playerUuid = player.getUniqueId();
        if (!isLoaded(playerUuid)) {
            MESSAGES.error(player, NOT_LOADED);
            return;
        }
        provider.getCosmetics(playerUuid).thenAccept(cosmetics ->
                scheduler.runForEntity(player, () -> onPlayerThread.accept(cosmetics)));
    }

    /**
     * Whether MCIdentity has the player loaded, read from its memory on any thread.
     *
     * <p>False means "show nothing and save nothing".</p>
     *
     * @param playerUuid The player's UUID.
     * @return False while the player is offline or still loading.
     */
    /**
     * Reads what a player wears for someone, answering on that reader's own thread.
     * @param reader   Who asked.
     * @param target   Whose cosmetics.
     * @param onAnswer Takes the cosmetics.
     */
    public void readCosmetics(CommandSender reader, Player target, Consumer<Cosmetics> onAnswer) {
        if (reader instanceof Player player && player.equals(target)) {
            withActiveCosmetics(target, onAnswer);
            return;
        }
        if (!isLoaded(target.getUniqueId())) {
            MESSAGES.error(reader, "That character is still loading. Try again in a moment.");
            return;
        }
        provider.getCosmetics(target.getUniqueId()).thenAccept(cosmetics -> {
            if (reader instanceof Player player) {
                scheduler.runForEntity(player, () -> onAnswer.accept(cosmetics));
            } else {
                onAnswer.accept(cosmetics);
            }
        });
    }

    /**
     * Saves a skin or an aura of a player for somebody else, from any thread, and tells the player.
     *
     * @param player The player.
     * @param skin   True for the skin, false for the aura.
     * @param value  The checked value, or null to clear.
     * @return A future containing the outcome.
     */
    public CompletableFuture<SaveResult> saveOf(Player player, boolean skin, String value) {
        CompletableFuture<SaveResult> result = new CompletableFuture<>();
        scheduler.runForEntity(player,
                () -> (skin ? saveSkin(player, value) : saveAura(player, value)).thenAccept(result::complete),
                () -> result.complete(SaveResult.REFUSED));
        return result.thenApply(outcome -> {
            if (outcome == SaveResult.SAVED) {
                String field = skin ? "skin" : "aura";
                if (value == null) {
                    alerts.warning(player.getUniqueId(), "cosmetic_changed", "Your " + field + " was taken off.");
                } else {
                    alerts.good(player.getUniqueId(), "cosmetic_changed", "You got a new " + field + ".");
                }
            }
            return outcome;
        });
    }

    public boolean isLoaded(UUID playerUuid) {
        return identity.isLoaded(playerUuid);
    }

    /**
     * Saves the player's skin.
     *
     * <p>The aura is left untouched.</p>
     *
     * @param player The player performing the change.
     * @param skin   The Base64 head texture, or null to clear it.
     * @return A future completing with the outcome. It never fails.
     */
    public CompletableFuture<SaveResult> saveSkin(Player player, String skin) {
        return save(player, MCIdentityCosmeticSetEvent.Kind.SKIN, skin);
    }

    /**
     * Saves the player's aura.
     *
     * <p>The skin is left untouched.</p>
     *
     * @param player The player performing the change.
     * @param aura   The aura system code, or null to clear it.
     * @return A future completing with the outcome. It never fails.
     */
    public CompletableFuture<SaveResult> saveAura(Player player, String aura) {
        return save(player, MCIdentityCosmeticSetEvent.Kind.AURA, aura);
    }

    /**
     * Fires the event and applies one field change.
     * @param player The player performing the change.
     * @param kind Which field is changing.
     * @param value The new value, or null to clear.
     * @return A future completing with the outcome. It never fails.
     */
    private CompletableFuture<SaveResult> save(Player player,
                                               MCIdentityCosmeticSetEvent.Kind kind, String value) {
        UUID playerUuid = player.getUniqueId();
        if (!isLoaded(playerUuid)) {
            return CompletableFuture.completedFuture(SaveResult.REFUSED);
        }

        MCIdentityCosmeticSetEvent event =
                new MCIdentityCosmeticSetEvent(player, playerUuid, kind, value);
        plugin.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return CompletableFuture.completedFuture(SaveResult.REFUSED);
        }

        if (!saving.add(playerUuid)) {
            return CompletableFuture.completedFuture(SaveResult.CHANGE_PENDING);
        }
        return CompletableFuture.completedFuture(playerUuid)
                .thenCompose(uuid -> kind == MCIdentityCosmeticSetEvent.Kind.SKIN
                        ? provider.saveSkin(uuid, value)
                        : provider.saveAura(uuid, value))
                .thenApply(done -> SaveResult.SAVED)
                .exceptionally(error -> {
                    LOGGER.log(Level.WARNING, "A cosmetic could not be saved", error);
                    return SaveResult.STORAGE_FAILED;
                })
                .whenComplete((result, error) -> saving.remove(playerUuid));
    }

    /** The outcome of a change. */
    public enum SaveResult {
        /** The change is stored. */
        SAVED,
        /** The player is not loaded, or a plugin cancelled the change. */
        REFUSED,
        /** The last change of the player is still being stored. */
        CHANGE_PENDING,
        /** Storage failed. */
        STORAGE_FAILED
    }
}
