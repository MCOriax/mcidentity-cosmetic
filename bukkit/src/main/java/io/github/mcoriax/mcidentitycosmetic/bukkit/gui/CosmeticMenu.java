package io.github.mcoriax.mcidentitycosmetic.bukkit.gui;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Marks an inventory as the cosmetic menu, so a chest with the same title is not taken for it. */
public final class CosmeticMenu implements InventoryHolder {

    private final Inventory inventory =
            Bukkit.createInventory(this, CosmeticGuiLayout.SIZE, CosmeticGuiLayout.TITLE);

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
