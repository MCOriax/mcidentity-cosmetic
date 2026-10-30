package io.github.mcoriax.mcidentitycosmetic.bukkit.listeners;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.gui.CosmeticGuiLayout;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

import java.util.Objects;

/**
 * Handles clicks in the cosmetic menu.
 *
 * <p>The menu is display-only: every click is cancelled so its items can never
 * be taken out, dragged around, or shift-clicked into the player's inventory.
 * That matters because the panes and heads are ordinary items — without the
 * cancel, a player could walk away with them.</p>
 */
public final class CosmeticGuiListener implements Listener {

    private final MCIdentityCosmeticService service;

    /**
     * @param service The runtime facade.
     */
    public CosmeticGuiListener(MCIdentityCosmeticService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    /**
     * Cancels interaction with the cosmetic menu and applies the close button.
     * @param event The inventory click.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!isCosmeticGui(event.getView().getTitle())) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == CosmeticGuiLayout.CLOSE_SLOT) {
            player.closeInventory();
            return;
        }

        if (CosmeticGuiLayout.isCosmeticSlot(slot)) {
            // The menu never changes a cosmetic itself; it only points at the
            // command, and only a player who may run that command is told of it.
            boolean skin = slot == CosmeticGuiLayout.SKIN_SLOT;
            if (Permissions.has(player, skin ? Permissions.SKIN : Permissions.AURA)) {
                Messages.info(player, skin
                        ? "Change your skin with /cosmetic skin."
                        : "Change your aura with /cosmetic aura.");
            }
        }
    }

    /**
     * Cancels dragging across the cosmetic menu.
     * @param event The inventory drag.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (isCosmeticGui(event.getView().getTitle())) {
            event.setCancelled(true);
        }
    }

    /**
     * Whether an inventory title identifies the cosmetic menu.
     * @param title The inventory title.
     * @return True when this listener owns the menu.
     */
    private boolean isCosmeticGui(String title) {
        return CosmeticGuiLayout.TITLE.equals(title);
    }
}
