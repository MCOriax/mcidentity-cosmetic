package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;

import io.github.mcoriax.mcidentitycosmetic.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.gui.OpenCosmeticGui;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Executor for {@code /cosmetic}.
 *
 * <p>With no arguments it opens the cosmetic menu for the identity the player is
 * wearing. The subcommands change one field at a time — never both — so a skin
 * change can never clear an aura.</p>
 */
public final class MCIdentityCosmeticCommand implements CommandExecutor {

    /**
     * Permission required by the administrative subcommands.
     */
    public static final String ADMIN_PERMISSION = Permissions.ADMIN;

    /**
     * The argument that clears a field instead of setting it.
     */
    private static final String CLEAR = "clear";

    private final Plugin plugin;
    private final MCIdentityCosmeticService service;

    /**
     * @param plugin  The owning plugin.
     * @param service The runtime facade.
     */
    public MCIdentityCosmeticCommand(Plugin plugin, MCIdentityCosmeticService service) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return require(sender, Permissions.USE) && handleOpen(sender);
        }

        return switch (args[0].toLowerCase()) {
            case "skin" -> require(sender, Permissions.SKIN) && handleSkin(sender, args);
            case "aura" -> require(sender, Permissions.AURA) && handleAura(sender, args);
            case "info" -> require(sender, Permissions.INFO) && handleInfo(sender);
            default -> {
                sendHelp(sender);
                yield true;
            }
        };
    }

    /**
     * Opens the cosmetic menu.
     * @param sender The command sender.
     * @return Always true.
     */
    private boolean handleOpen(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can open the cosmetic menu.");
            return true;
        }
        OpenCosmeticGui.execute(plugin, service, player);
        return true;
    }

    /**
     * Reports what the wearer's identity is currently wearing.
     * @param sender The command sender.
     * @return Always true.
     */
    private boolean handleInfo(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can inspect their cosmetics.");
            return true;
        }
        ActiveIdentity identity = service.activeIdentity(player).orElse(null);
        if (identity == null) {
            Messages.error(player, "You must be wearing an identity to inspect cosmetics.");
            return true;
        }

        service.provider().getCosmetics(identity.identityUuid()).thenAccept(cosmetics ->
                Schedulers.runForEntity(player, () -> {
                    Messages.info(player, "Cosmetics worn by your active identity:");
                    player.sendMessage(ChatColor.GRAY + "  Skin: " + ChatColor.WHITE
                            + (cosmetics.hasSkin() ? "equipped" : "none"));
                    player.sendMessage(ChatColor.GRAY + "  Aura: " + ChatColor.WHITE
                            + (cosmetics.hasAura() ? Messages.sanitize(cosmetics.aura()) : "none"));
                }, null));
        return true;
    }

    /**
     * Sets or clears the skin.
     * @param sender The command sender.
     * @param args The raw arguments.
     * @return Always true.
     */
    private boolean handleSkin(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can change a skin.");
            return true;
        }
        if (!player.hasPermission(ADMIN_PERMISSION)) {
            Messages.error(player, "You do not have permission to change skins.");
            return true;
        }
        if (args.length < 2) {
            Messages.error(player, "Usage: /cosmetic skin <texture_base64|clear>");
            return true;
        }

        String value = CLEAR.equalsIgnoreCase(args[1]) ? null : args[1];
        apply(player, service.saveSkin(player, value),
                value == null ? "Cleared your skin." : "Updated your skin.");
        return true;
    }

    /**
     * Sets or clears the aura.
     * @param sender The command sender.
     * @param args The raw arguments.
     * @return Always true.
     */
    private boolean handleAura(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can change an aura.");
            return true;
        }
        if (!player.hasPermission(ADMIN_PERMISSION)) {
            Messages.error(player, "You do not have permission to change auras.");
            return true;
        }
        if (args.length < 2) {
            Messages.error(player, "Usage: /cosmetic aura <code|clear>");
            return true;
        }

        String value = CLEAR.equalsIgnoreCase(args[1]) ? null : args[1];
        apply(player, service.saveAura(player, value),
                value == null ? "Cleared your aura." : "Updated your aura.");
        return true;
    }

    /**
     * Reports the outcome of a change on the player's own thread.
     * @param player The player.
     * @param result The pending change.
     * @param successMessage The message shown when it saved.
     */
    private void apply(Player player, CompletableFuture<Boolean> result, String successMessage) {
        result.thenAccept(saved -> Schedulers.runForEntity(player, () -> {
            if (saved) {
                Messages.success(player, successMessage);
            } else {
                Messages.error(player, "That cosmetic change was refused. "
                        + "You may not be wearing an identity.");
            }
        }, null));
    }

    /**
     * Sends the usage summary.
     * @param sender The recipient.
     */
    private void sendHelp(CommandSender sender) {
        Messages.info(sender, "Cosmetics belong to the identity you are wearing.");
        sender.sendMessage(ChatColor.GRAY + "  /cosmetic"
                + ChatColor.DARK_GRAY + " — open the cosmetic menu");
        sender.sendMessage(ChatColor.GRAY + "  /cosmetic info"
                + ChatColor.DARK_GRAY + " — show what your identity wears");
        sender.sendMessage(ChatColor.GRAY + "  /cosmetic skin <texture_base64|clear>"
                + ChatColor.DARK_GRAY + " — set or clear the skin");
        sender.sendMessage(ChatColor.GRAY + "  /cosmetic aura <code|clear>"
                + ChatColor.DARK_GRAY + " — set or clear the aura");
    }

    /**
     * Checks a permission, telling the sender when they lack it.
     *
     * <p>Returns true on success so a dispatch arm can read
     * {@code require(...) && handle(...)} and short-circuit cleanly.</p>
     *
     * @param sender The command sender.
     * @param node   The permission node required.
     * @return True when the sender holds the node.
     */
    private boolean require(CommandSender sender, String node) {
        if (sender.hasPermission(node)) {
            return true;
        }
        Messages.error(sender, "You do not have permission to do that.");
        return true;
    }
}
