package io.github.mcoriax.mcidentitycosmetic.bukkit.gui;

import io.github.mcoriax.mcidentitycosmetic.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.List;

/**
 * Renders the cosmetic menu for the identity a player is currently wearing.
 *
 * <p>The read is asynchronous, so the menu is opened back on the thread that
 * owns the player — opening an inventory is entity-bound work.</p>
 */
public final class OpenCosmeticGui {

    private OpenCosmeticGui() {
    }

    /**
     * Opens the cosmetic menu.
     *
     * @param plugin  The owning plugin, used for scheduling.
     * @param service The runtime facade.
     * @param player  The player to open the menu for.
     */
    public static void execute(Plugin plugin, MCIdentityCosmeticService service, Player player) {
        ActiveIdentity identity = service.activeIdentity(player).orElse(null);
        if (identity == null) {
            Messages.error(player, "You must be wearing an identity to manage cosmetics.");
            return;
        }

        service.provider().getCosmetics(identity.identityUuid()).thenAccept(cosmetics ->
                Schedulers.runForEntity(player, () -> player.openInventory(build(cosmetics)), null));
    }

    /**
     * Builds the menu contents.
     * @param cosmetics The identity's current appearance.
     * @return The rendered inventory.
     */
    private static Inventory build(Cosmetics cosmetics) {
        Inventory gui = Bukkit.createInventory(null, CosmeticGuiLayout.SIZE, CosmeticGuiLayout.TITLE);

        ItemStack filler = item(Material.BLACK_STAINED_GLASS_PANE, "", null);
        for (int i = 0; i < CosmeticGuiLayout.SIZE; i++) {
            gui.setItem(i, filler);
        }

        gui.setItem(CosmeticGuiLayout.CLOSE_SLOT,
                item(Material.BARRIER, ChatColor.RED + "Close", null));

        gui.setItem(CosmeticGuiLayout.SKIN_SLOT, cosmetics.hasSkin()
                ? item(Material.PLAYER_HEAD, ChatColor.GREEN + "Skin",
                        List.of(ChatColor.GRAY + "A skin is equipped."))
                : item(Material.PLAYER_HEAD, ChatColor.GRAY + "Skin",
                        List.of(ChatColor.DARK_GRAY + "None — the profession default is used.")));

        gui.setItem(CosmeticGuiLayout.AURA_SLOT, cosmetics.hasAura()
                ? item(Material.NETHER_STAR, ChatColor.GREEN + "Aura",
                        List.of(ChatColor.GRAY + Messages.sanitize(cosmetics.aura())))
                : item(Material.NETHER_STAR, ChatColor.GRAY + "Aura",
                        List.of(ChatColor.DARK_GRAY + "None — no aura is worn.")));

        return gui;
    }

    /**
     * Builds a named menu item.
     * @param material The material to use.
     * @param name The display name.
     * @param lore The lore lines, or null for none.
     * @return The item.
     */
    private static ItemStack item(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null) {
                meta.setLore(lore);
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
