package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.gui.OpenCosmeticGui;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

/**
 * The bare {@code /cosmetic}: opens the cosmetic menu.
 */
final class OpenMenuSubcommand extends PlayerSubcommand {

    private final Plugin plugin;
    private final MCIdentityCosmeticService service;

    /**
     * @param plugin  The owning plugin.
     * @param service The runtime facade.
     */
    OpenMenuSubcommand(Plugin plugin, MCIdentityCosmeticService service) {
        super("", Permissions.USE, "/cosmetic", "open the cosmetic menu",
                "Only a player can open the cosmetic menu.");
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    void execute(Player player, String[] args) {
        OpenCosmeticGui.execute(plugin, service, player);
    }
}
