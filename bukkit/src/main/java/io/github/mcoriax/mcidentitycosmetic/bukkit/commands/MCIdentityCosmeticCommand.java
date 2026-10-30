package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Locale;

/**
 * Executor for {@code /cosmetic}.
 *
 * <p>With no arguments it opens the cosmetic menu for the identity the player is
 * wearing; otherwise it dispatches to the named {@link CosmeticSubcommand}. Every
 * subcommand's node is checked here, before its handler runs.</p>
 */
public final class MCIdentityCosmeticCommand implements CommandExecutor {

    /**
     * Every subcommand, the bare {@code /cosmetic} first, in help order.
     */
    private final List<CosmeticSubcommand> subcommands;

    /**
     * @param plugin  The owning plugin.
     * @param service The runtime facade.
     */
    public MCIdentityCosmeticCommand(Plugin plugin, MCIdentityCosmeticService service) {
        this.subcommands = List.of(
                new OpenMenuSubcommand(plugin, service),
                new InfoSubcommand(service),
                SetCosmeticSubcommand.skin(service),
                SetCosmeticSubcommand.aura(service));
    }

    /**
     * Gets every subcommand, the bare {@code /cosmetic} included.
     * @return The subcommands, in help order.
     */
    public List<CosmeticSubcommand> subcommands() {
        return subcommands;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        for (CosmeticSubcommand subcommand : subcommands) {
            if (subcommand.name().equals(name)) {
                if (Permissions.has(sender, subcommand.permission())) {
                    subcommand.execute(sender, args);
                } else {
                    Messages.error(sender, "You do not have permission to do that.");
                }
                return true;
            }
        }
        sendHelp(sender);
        return true;
    }

    /**
     * Sends the usage summary, listing only what the sender may run.
     * @param sender The recipient.
     */
    private void sendHelp(CommandSender sender) {
        Messages.info(sender, "Cosmetics belong to the identity you are wearing.");
        for (CosmeticSubcommand subcommand : subcommands) {
            if (Permissions.has(sender, subcommand.permission())) {
                sender.sendMessage(ChatColor.GRAY + "  " + subcommand.usage()
                        + ChatColor.DARK_GRAY + " — " + subcommand.description());
            }
        }
    }
}
