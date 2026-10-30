package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import org.bukkit.command.CommandSender;

/**
 * One {@code /cosmetic} subcommand: its name, the node guarding it, its usage
 * line, and its handler.
 *
 * <p>The dispatcher checks {@link #permission()} before calling
 * {@link #execute}, and the help text and tab completion read the same node, so
 * the three can never disagree.</p>
 */
public interface CosmeticSubcommand {

    /**
     * The first argument selecting this subcommand.
     * @return The name, or an empty string for the bare {@code /cosmetic}.
     */
    String name();

    /**
     * The node a sender must hold.
     * @return One of the nodes in {@code Permissions}.
     */
    String permission();

    /**
     * The usage shown in the help text.
     * @return The usage, starting with {@code /cosmetic}.
     */
    String usage();

    /**
     * What the subcommand does, shown in the help text.
     * @return The description.
     */
    String description();

    /**
     * Runs the subcommand for a sender already known to hold its node.
     * @param sender The command sender.
     * @param args The raw arguments, the subcommand name included.
     */
    void execute(CommandSender sender, String[] args);
}
