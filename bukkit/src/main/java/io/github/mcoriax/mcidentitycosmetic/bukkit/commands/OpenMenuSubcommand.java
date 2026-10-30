package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.gui.OpenCosmeticGui;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

/**
 * The bare {@code /cosmetic}: opens the cosmetic menu.
 */
final class OpenMenuSubcommand implements CosmeticSubcommand {

    private final Plugin plugin;
    private final MCIdentityCosmeticService service;

    /**
     * @param plugin  The owning plugin.
     * @param service The runtime facade.
     */
    OpenMenuSubcommand(Plugin plugin, MCIdentityCosmeticService service) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public String name() {
        return "";
    }

    @Override
    public String permission() {
        return Permissions.USE;
    }

    @Override
    public String usage() {
        return "/cosmetic";
    }

    @Override
    public String description() {
        return "open the cosmetic menu";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can open the cosmetic menu.");
            return;
        }
        OpenCosmeticGui.execute(plugin, service, player);
    }
}
