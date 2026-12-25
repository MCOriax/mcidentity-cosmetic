package io.github.mcoriax.mcidentitycosmetic.bukkit.listeners;

import io.github.mcoriax.mcidentitycosmetic.bukkit.gui.CosmeticGuiLayout;
import io.github.mcoriax.mcidentitycosmetic.bukkit.gui.CosmeticMenu;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

import static io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.MESSAGES;

/**
 * Handles clicks in the cosmetic menu.
 *
 * <p>The menu is display-only: every click is cancelled so its items can never
 * be taken out, dragged around, or shift-clicked into the player's inventory.
 * That matters because the panes and heads are ordinary items — without the
 * cancel, a player could walk away with them.</p>
 */
public final class CosmeticGuiListener implements Listener {

    /**
     * Cancels interaction with the cosmetic menu and applies the close button.
     * @param event The inventory click.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!isCosmeticGui(event.getInventory())) {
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
                MESSAGES.info(player, skin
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
        if (isCosmeticGui(event.getInventory())) {
            event.setCancelled(true);
        }
    }

    private static boolean isCosmeticGui(Inventory inventory) {
        return inventory.getHolder() instanceof CosmeticMenu;
    }
}
