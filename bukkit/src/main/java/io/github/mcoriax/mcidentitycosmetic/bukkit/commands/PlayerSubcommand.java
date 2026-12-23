package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.MESSAGES;

/**
 * A {@link CosmeticSubcommand} only a player can run, since every cosmetic
 * belongs to the player a player is wearing. Holds the subcommand's fixed
 * description and refuses any other sender.
 */
abstract class PlayerSubcommand implements CosmeticSubcommand {

    private final String name;
    private final String permission;
    private final String usage;
    private final String description;

    /**
     * The error shown to a sender who is not a player.
     */
    private final String playerOnlyMessage;

    /**
     * @param name The first argument selecting it, empty for the bare command.
     * @param permission The node guarding it.
     * @param usage The usage line.
     * @param description What it does.
     * @param playerOnlyMessage The error shown to a sender who is not a player.
     */
    PlayerSubcommand(String name, String permission, String usage, String description,
                     String playerOnlyMessage) {
        this.name = name;
        this.permission = permission;
        this.usage = usage;
        this.description = description;
        this.playerOnlyMessage = playerOnlyMessage;
    }

    /**
     * Runs the subcommand for a player already known to hold its node.
     * @param player The player.
     * @param args The raw arguments, the subcommand name included.
     */
    abstract void execute(Player player, String[] args);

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

    @Override
    public final void execute(CommandSender sender, String[] args) {
        if (sender instanceof Player player) {
            execute(player, args);
        } else {
            MESSAGES.error(sender, playerOnlyMessage);
        }
    }
}
