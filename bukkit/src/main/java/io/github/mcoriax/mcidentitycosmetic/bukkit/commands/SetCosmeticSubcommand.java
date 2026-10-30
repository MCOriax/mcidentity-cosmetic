package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;

/**
 * {@code /cosmetic skin} and {@code /cosmetic aura}: each sets or clears one
 * cosmetic field — never both, so a skin change can never clear an aura.
 *
 * <p>The two differ only in their wording, node and save call, so they are two
 * instances of this class, built by {@link #skin} and {@link #aura}.</p>
 */
final class SetCosmeticSubcommand implements CosmeticSubcommand {

    /**
     * The argument that clears a field instead of setting it.
     */
    static final String CLEAR = "clear";

    /**
     * The field's name with its article, as used in messages ("a skin").
     */
    private final String article;

    /**
     * The field's name, as used in messages ("skin").
     */
    private final String field;

    /**
     * The node guarding this subcommand.
     */
    private final String permission;

    /**
     * The usage line.
     */
    private final String usage;

    /**
     * Saves a new value, or null to clear, on the identity the player wears.
     */
    private final BiFunction<Player, String, CompletableFuture<Boolean>> save;

    /**
     * @param article    The field's name with its article, e.g. "a skin".
     * @param field      The field's name, e.g. "skin".
     * @param permission The node guarding this subcommand.
     * @param valueName  The name of the value argument in the usage line.
     * @param save       Saves the value on the identity the player wears.
     */
    private SetCosmeticSubcommand(String article, String field, String permission, String valueName,
                                  BiFunction<Player, String, CompletableFuture<Boolean>> save) {
        this.article = article;
        this.field = field;
        this.permission = permission;
        this.usage = "/cosmetic " + field + " <" + valueName + "|" + CLEAR + ">";
        this.save = save;
    }

    /**
     * Builds {@code /cosmetic skin}.
     * @param service The runtime facade.
     * @return The subcommand.
     */
    static SetCosmeticSubcommand skin(MCIdentityCosmeticService service) {
        return new SetCosmeticSubcommand("a skin", "skin", Permissions.SKIN, "texture_base64", service::saveSkin);
    }

    /**
     * Builds {@code /cosmetic aura}.
     * @param service The runtime facade.
     * @return The subcommand.
     */
    static SetCosmeticSubcommand aura(MCIdentityCosmeticService service) {
        return new SetCosmeticSubcommand("an aura", "aura", Permissions.AURA, "code", service::saveAura);
    }

    @Override
    public String permission() {
        return permission;
    }

    @Override
    public String usage() {
        return usage;
    }

    @Override
    public String name() {
        return field;
    }

    @Override
    public String description() {
        return "set or clear the " + field;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can change " + article + ".");
            return;
        }
        if (args.length < 2) {
            Messages.error(player, "Usage: " + usage());
            return;
        }

        String value = CLEAR.equalsIgnoreCase(args[1]) ? null : args[1];
        String successMessage = value == null ? "Cleared your " + field + "." : "Updated your " + field + ".";
        report(player, save.apply(player, value), successMessage);
    }

    /**
     * Reports the outcome of a change on the player's own thread.
     * @param player The player.
     * @param result The pending change.
     * @param successMessage The message shown when it saved.
     */
    private static void report(Player player, CompletableFuture<Boolean> result, String successMessage) {
        result.thenAccept(saved -> Schedulers.runForEntity(player, () -> {
            if (saved) {
                Messages.success(player, successMessage);
            } else {
                Messages.error(player, "That cosmetic change was refused. "
                        + "You may not be wearing an identity.");
            }
        }, null));
    }
}
