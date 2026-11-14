package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcoriax.mcidentitycosmetic.api.CosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.api.ProfessionSource;
import io.github.mcoriax.mcidentitycosmetic.api.model.ActiveProfession;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import io.github.mcoriax.mcidentitycosmetic.bukkit.event.MCIdentityCosmeticSetEvent;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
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

    private final Plugin plugin;
    private final CosmeticProvider provider;
    private final ProfessionSource professionSource;

    /**
     * @param plugin         The owning plugin, used to fire events.
     * @param provider       The storage facade.
     * @param professionSource Resolves which profession a player is wearing.
     */
    public MCIdentityCosmeticService(Plugin plugin, CosmeticProvider provider,
                                     ProfessionSource professionSource) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.professionSource = Objects.requireNonNull(professionSource, "professionSource");
    }

    /**
     * @return The storage facade.
     */
    public CosmeticProvider provider() {
        return provider;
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
        ActiveProfession worn = activeProfession(player).orElse(null);
        if (worn == null) {
            Messages.error(player, noProfessionMessage);
            return;
        }
        provider.getCosmetics(worn.playerUuid()).thenAccept(cosmetics ->
                Schedulers.runForEntity(player, () -> onPlayerThread.accept(cosmetics), null));
    }

    /**
     * Resolves the profession a player is currently wearing.
     *
     * <p>Empty means "show nothing": MCIdentity has not loaded the player yet,
     * or could not be reached.</p>
     *
     * @param player The player.
     * @return The worn profession keyed by the player's UUID, or empty when
     *         there is none.
     */
    public Optional<ActiveProfession> activeProfession(Player player) {
        if (player == null) {
            return Optional.empty();
        }
        UUID playerUuid = player.getUniqueId();
        return professionSource.activeProfession(playerUuid)
                .map(code -> new ActiveProfession(playerUuid, code));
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
        ActiveProfession worn = activeProfession(player).orElse(null);
        if (worn == null) {
            return CompletableFuture.completedFuture(false);
        }

        MCIdentityCosmeticSetEvent event =
                new MCIdentityCosmeticSetEvent(player, worn.playerUuid(), kind, value);
        plugin.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return CompletableFuture.completedFuture(false);
        }

        CompletableFuture<Void> write = kind == MCIdentityCosmeticSetEvent.Kind.SKIN
                ? provider.saveSkin(worn.playerUuid(), value)
                : provider.saveAura(worn.playerUuid(), value);
        return write.thenApply(ignored -> true);
    }
}
