package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Locale;

import static io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.MESSAGES;

/**
 * Executor for {@code /cosmetic}.
 *
 * <p>With no arguments it opens the cosmetic menu for the player the player is
 * wearing; otherwise it dispatches to the named {@link CosmeticSubcommand}. Every
 * subcommand's node is checked here, before its handler runs.</p>
 */
public final class MCIdentityCosmeticCommand implements CommandExecutor {

    /**
     * Every subcommand, the bare {@code /cosmetic} first, in help order.
     */
    private final List<CosmeticSubcommand> subcommands;

    /**
     * @param scheduler Answers a player on their own thread.
     * @param service   The runtime facade.
     */
    public MCIdentityCosmeticCommand(PlatformScheduler scheduler, MCIdentityCosmeticService service) {
        this.subcommands = List.of(
                new OpenMenuSubcommand(service),
                new InfoSubcommand(service),
                SetCosmeticSubcommand.skin(scheduler, service),
                SetCosmeticSubcommand.aura(scheduler, service));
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
                    MESSAGES.error(sender, "You do not have permission to do that.");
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
        MESSAGES.info(sender, "Cosmetics belong to the identity you are wearing.");
        for (CosmeticSubcommand subcommand : subcommands) {
            if (Permissions.has(sender, subcommand.permission())) {
                sender.sendMessage(ChatColor.GRAY + "  " + subcommand.usage()
                        + ChatColor.DARK_GRAY + " — " + subcommand.description());
            }
        }
        if (Permissions.has(sender, Permissions.VERSION)) {
            sender.sendMessage(ChatColor.GRAY + "  /cosmetic version check"
                    + ChatColor.DARK_GRAY + " — check for a newer version");
        }
    }
}
