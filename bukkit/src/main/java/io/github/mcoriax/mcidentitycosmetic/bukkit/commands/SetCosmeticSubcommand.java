package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

/**
 * A subcommand that sets or clears one cosmetic field — never both, so a skin
 * change can never clear an aura.
 */
abstract class SetCosmeticSubcommand implements CosmeticSubcommand {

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
     * @param article The field's name with its article, e.g. "a skin".
     * @param field   The field's name, e.g. "skin".
     */
    SetCosmeticSubcommand(String article, String field) {
        this.article = article;
        this.field = field;
    }

    /**
     * Saves the new value on the identity the player wears.
     * @param player The player.
     * @param value The new value, or null to clear.
     * @return Whether it was saved.
     */
    abstract CompletableFuture<Boolean> save(Player player, String value);

    @Override
    public final String name() {
        return field;
    }

    @Override
    public final String description() {
        return "set or clear the " + field;
    }

    @Override
    public final void execute(CommandSender sender, String[] args) {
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
        report(player, save(player, value), successMessage);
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
