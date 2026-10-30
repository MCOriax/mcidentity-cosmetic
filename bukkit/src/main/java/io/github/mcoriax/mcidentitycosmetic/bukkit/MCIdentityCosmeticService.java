package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcoriax.mcidentitycosmetic.api.CosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.api.IdentitySource;
import io.github.mcoriax.mcidentitycosmetic.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import io.github.mcoriax.mcidentitycosmetic.bukkit.event.MCIdentityCosmeticSetEvent;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * The runtime facade every listener and command goes through.
 *
 * <p>It pairs the storage provider with the identity lookup, so callers never
 * have to remember that a cosmetic belongs to an identity rather than a player —
 * they pass a {@link Player}, and this class resolves which identity that
 * currently means.</p>
 */
public final class MCIdentityCosmeticService {

    private final Plugin plugin;
    private final CosmeticProvider provider;
    private final IdentitySource identitySource;

    /**
     * @param plugin         The owning plugin, used to fire events.
     * @param provider       The storage facade.
     * @param identitySource Resolves which identity a player is wearing.
     */
    public MCIdentityCosmeticService(Plugin plugin, CosmeticProvider provider,
                                     IdentitySource identitySource) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.identitySource = Objects.requireNonNull(identitySource, "identitySource");
    }

    /**
     * @return The storage facade.
     */
    public CosmeticProvider provider() {
        return provider;
    }

    /**
     * Reads what the player's active identity wears, then hands it to
     * {@code onPlayerThread} on the thread that owns the player.
     *
     * @param player The player.
     * @param noIdentityMessage The error shown, and nothing read, when the
     *                          player wears no identity.
     * @param onPlayerThread Receives the identity's cosmetics.
     */
    public void withActiveCosmetics(Player player, String noIdentityMessage, Consumer<Cosmetics> onPlayerThread) {
        ActiveIdentity identity = activeIdentity(player).orElse(null);
        if (identity == null) {
            Messages.error(player, noIdentityMessage);
            return;
        }
        provider.getCosmetics(identity.identityUuid()).thenAccept(cosmetics ->
                Schedulers.runForEntity(player, () -> onPlayerThread.accept(cosmetics), null));
    }

    /**
     * Resolves the identity a player is currently wearing.
     *
     * <p>Empty means "show nothing". Never substitute a player-keyed lookup:
     * cosmetics belong to identities.</p>
     *
     * @param player The player.
     * @return The active identity, or empty when there is none.
     */
    public Optional<ActiveIdentity> activeIdentity(Player player) {
        return player == null ? Optional.empty() : identitySource.activeIdentity(player.getUniqueId());
    }

    /**
     * Saves the skin for the identity the player is currently wearing.
     *
     * <p>The aura is left untouched. The identity is resolved once, up front, so
     * a player who swaps identity mid-interaction cannot write to the identity
     * they just left.</p>
     *
     * @param player The player performing the change.
     * @param skin   The Base64 head texture, or null to clear it.
     * @return A future completing with true when the change was saved.
     */
    public CompletableFuture<Boolean> saveSkin(Player player, String skin) {
        return save(player, MCIdentityCosmeticSetEvent.Kind.SKIN, skin);
    }

    /**
     * Saves the aura for the identity the player is currently wearing.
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
        ActiveIdentity identity = activeIdentity(player).orElse(null);
        if (identity == null) {
            return CompletableFuture.completedFuture(false);
        }

        MCIdentityCosmeticSetEvent event =
                new MCIdentityCosmeticSetEvent(player, identity.identityUuid(), kind, value);
        plugin.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return CompletableFuture.completedFuture(false);
        }

        CompletableFuture<Void> write = kind == MCIdentityCosmeticSetEvent.Kind.SKIN
                ? provider.saveSkin(identity.identityUuid(), value)
                : provider.saveAura(identity.identityUuid(), value);
        return write.thenApply(ignored -> true);
    }
}
