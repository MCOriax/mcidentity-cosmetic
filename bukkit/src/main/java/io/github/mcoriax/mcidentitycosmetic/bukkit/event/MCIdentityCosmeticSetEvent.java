package io.github.mcoriax.mcidentitycosmetic.bukkit.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * Fired when a cosmetic is about to be saved onto a player, or cleared from
 * one.
 *
 * <p>Fired after the plugin has resolved the player the change applies to,
 * so a listener never has to repeat that lookup. Cancelling stops the write.</p>
 *
 * <p>Supports Folia's asynchronous execution context.</p>
 */
public class MCIdentityCosmeticSetEvent extends Event implements Cancellable {

    /**
     * Which of the two independent cosmetic fields is changing.
     */
    public enum Kind {
        /**
         * The Base64 head texture.
         */
        SKIN,
        /**
         * The aura system code.
         */
        AURA
    }

    /**
     * The handlers for this event.
     */
    private static final HandlerList handlers = new HandlerList();

    /**
     * The player making the change.
     */
    private final Player player;

    /**
     * The player the change applies to.
     */
    private final UUID playerUuid;

    /**
     * Which field is changing.
     */
    private final Kind kind;

    /**
     * The new value, or null when the field is being cleared.
     */
    private final String value;

    /**
     * Whether the event is cancelled.
     */
    private boolean cancelled;

    /**
     * Creates a new cosmetic set event.
     * Automatically determines if the event is asynchronous based on the current thread.
     * @param player The player making the change.
     * @param playerUuid The player the change applies to.
     * @param kind Which field is changing.
     * @param value The new value, or null to clear.
     */
    public MCIdentityCosmeticSetEvent(Player player, UUID playerUuid, Kind kind, String value) {
        super(!Bukkit.isPrimaryThread());
        this.player = player;
        this.playerUuid = playerUuid;
        this.kind = kind;
        this.value = value;
    }

    /**
     * Gets the player making the change.
     * @return The player.
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets the player the change applies to.
     *
     * @return The player's UUID.
     */
    public UUID getPlayerUuid() {
        return playerUuid;
    }

    /**
     * Gets which field is changing.
     *
     * <p>The two fields are independent: a skin change never touches the aura,
     * and the reverse.</p>
     * @return The field kind.
     */
    public Kind getKind() {
        return kind;
    }

    /**
     * Gets the new value.
     * @return The new value, or null when the field is being cleared.
     */
    public String getValue() {
        return value;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    /**
     * Gets the handlers for this event.
     * @return The handler list.
     */
    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    /**
     * Gets the handler list for this event.
     * @return The handler list.
     */
    public static HandlerList getHandlerList() {
        return handlers;
    }
}
