package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.SaveResult;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.common.CosmeticValues;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

import static io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.MESSAGES;

/**
 * {@code /cosmetic skin} and {@code /cosmetic aura}: each sets or clears one
 * cosmetic field — never both, so a skin change can never clear an aura.
 *
 * <p>The two differ only in their wording, node and save call, so they are two
 * instances of this class, built by {@link #skin} and {@link #aura}.</p>
 */
final class SetCosmeticSubcommand extends PlayerSubcommand {

    /**
     * The argument that clears a field instead of setting it.
     */
    static final String CLEAR = "clear";

    /**
     * The field's name, as used in messages ("skin").
     */
    private final String field;

    /**
     * Saves a new value, or null to clear, on the player the player wears.
     */
    private final BiFunction<Player, String, CompletableFuture<SaveResult>> save;

    /**
     * Checks a value, and throws an {@link IllegalArgumentException} that says what is wrong.
     */
    private final UnaryOperator<String> check;

    private final PlatformScheduler scheduler;

    /**
     * @param article    The field's name with its article, e.g. "a skin".
     * @param field      The field's name, e.g. "skin".
     * @param permission The node guarding this subcommand.
     * @param valueName  The name of the value argument in the usage line.
     * @param scheduler  Answers the player on their own thread.
     * @param check      Checks a value before it is saved.
     * @param save       Saves the value on the player the player wears.
     */
    private SetCosmeticSubcommand(String article, String field, String permission, String valueName,
                                  PlatformScheduler scheduler, UnaryOperator<String> check,
                                  BiFunction<Player, String, CompletableFuture<SaveResult>> save) {
        super(field, permission, "/cosmetic " + field + " <" + valueName + "|" + CLEAR + ">",
                "set or clear the " + field, "Only a player can change " + article + ".");
        this.field = field;
        this.scheduler = scheduler;
        this.check = check;
        this.save = save;
    }

    /**
     * Builds {@code /cosmetic skin}.
     * @param scheduler Answers the player on their own thread.
     * @param service The runtime facade.
     * @return The subcommand.
     */
    static SetCosmeticSubcommand skin(PlatformScheduler scheduler, MCIdentityCosmeticService service) {
        return new SetCosmeticSubcommand("a skin", "skin", Permissions.SKIN, "texture_base64",
                scheduler, CosmeticValues::skin, service::saveSkin);
    }

    /**
     * Builds {@code /cosmetic aura}.
     * @param scheduler Answers the player on their own thread.
     * @param service The runtime facade.
     * @return The subcommand.
     */
    static SetCosmeticSubcommand aura(PlatformScheduler scheduler, MCIdentityCosmeticService service) {
        return new SetCosmeticSubcommand("an aura", "aura", Permissions.AURA, "code",
                scheduler, CosmeticValues::aura, service::saveAura);
    }

    @Override
    void execute(Player player, String[] args) {
        if (args.length < 2) {
            MESSAGES.error(player, "Usage: " + usage());
            return;
        }

        String value;
        try {
            value = CLEAR.equalsIgnoreCase(args[1]) ? null : check.apply(args[1]);
        } catch (IllegalArgumentException e) {
            MESSAGES.error(player, e.getMessage());
            return;
        }
        String successMessage = value == null ? "Cleared your " + field + "." : "Updated your " + field + ".";
        report(player, save.apply(player, value), successMessage);
    }

    /**
     * Reports the outcome of a change on the player's own thread.
     * @param player The player.
     * @param result The pending change.
     * @param successMessage The message shown when it saved.
     */
    private void report(Player player, CompletableFuture<SaveResult> result, String successMessage) {
        result.thenAccept(outcome -> scheduler.runForEntity(player, () -> {
            switch (outcome) {
                case SAVED -> MESSAGES.success(player, successMessage);
                case REFUSED -> MESSAGES.error(player, "That cosmetic change was refused. "
                        + "Your character may still be loading.");
                case CHANGE_PENDING -> MESSAGES.error(player,
                        "Your last change is still being saved. Try again in a moment.");
                case STORAGE_FAILED -> MESSAGES.error(player,
                        "Your " + field + " could not be saved. Try again later.");
            }
        }));
    }
}
