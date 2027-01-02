package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.MESSAGES;

/**
 * A subcommand about the sender, or about a named online player for a sender with its {@code .others} node.
 */
abstract class TargetSubcommand implements CosmeticSubcommand {

    private final String name;
    private final String permission;
    private final String usage;
    private final String description;

    TargetSubcommand(String name, String permission, String usage, String description) {
        this.name = name;
        this.permission = permission;
        this.usage = usage;
        this.description = description;
    }

    @Override
    public final String name() {
        return name;
    }

    @Override
    public final String permission() {
        return permission;
    }

    @Override
    public final String usage() {
        return usage;
    }

    @Override
    public final String description() {
        return description;
    }

    /**
     * Finds whom the subcommand is about, and tells the sender why when there is nobody.
     * @param sender     The sender.
     * @param playerName The named player, or null for the sender.
     * @param othersNode The node needed to name a player.
     * @return The player, or null.
     */
    static Player target(CommandSender sender, String playerName, String othersNode) {
        if (playerName == null) {
            if (sender instanceof Player player) {
                return player;
            }
            MESSAGES.error(sender, "Name a player: the console wears nothing.");
            return null;
        }
        if (!Permissions.has(sender, othersNode)) {
            MESSAGES.error(sender, "You do not have permission to do that.");
            return null;
        }
        Player target = sender.getServer().getPlayerExact(playerName);
        if (target == null) {
            MESSAGES.error(sender, "That player is not online.");
        }
        return target;
    }
}
