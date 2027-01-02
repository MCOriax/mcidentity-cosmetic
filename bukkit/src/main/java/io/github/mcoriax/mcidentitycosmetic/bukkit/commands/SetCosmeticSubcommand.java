package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.SaveResult;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.common.CosmeticValues;
import org.bukkit.command.CommandSender;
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
final class SetCosmeticSubcommand extends TargetSubcommand {

    /**
     * The argument that clears a field instead of setting it.
     */
    static final String CLEAR = "clear";

    /**
     * The field's name, as used in messages ("skin").
     */
    private final String field;

    private final String othersNode;

    /**
     * Saves a new value, or null to clear, on the player the player wears.
     */
    private final BiFunction<Player, String, CompletableFuture<SaveResult>> save;

    /** Saves for somebody else, and tells the player. */
    private final BiFunction<Player, String, CompletableFuture<SaveResult>> saveOf;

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
    private SetCosmeticSubcommand(String field, String permission, String othersNode, String valueName,
                                  PlatformScheduler scheduler, UnaryOperator<String> check,
                                  BiFunction<Player, String, CompletableFuture<SaveResult>> save,
                                  BiFunction<Player, String, CompletableFuture<SaveResult>> saveOf) {
        super(field, permission, "/cosmetic " + field + " <" + valueName + "|" + CLEAR + ">",
                "set or clear the " + field);
        this.field = field;
        this.othersNode = othersNode;
        this.scheduler = scheduler;
        this.check = check;
        this.save = save;
        this.saveOf = saveOf;
    }

    static SetCosmeticSubcommand skin(PlatformScheduler scheduler, MCIdentityCosmeticService service) {
        return new SetCosmeticSubcommand("skin", Permissions.SKIN, Permissions.SKIN_OTHERS, "texture_base64",
                scheduler, CosmeticValues::skin, service::saveSkin,
                (player, value) -> service.saveOf(player, true, value));
    }

    static SetCosmeticSubcommand aura(PlatformScheduler scheduler, MCIdentityCosmeticService service) {
        return new SetCosmeticSubcommand("aura", Permissions.AURA, Permissions.AURA_OTHERS, "code",
                scheduler, CosmeticValues::aura, service::saveAura,
                (player, value) -> service.saveOf(player, false, value));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            MESSAGES.error(sender, "Usage: " + usage());
            return;
        }
        Player target = target(sender, args.length > 2 ? args[2] : null, othersNode);
        if (target == null) {
            return;
        }

        String value;
        try {
            value = CLEAR.equalsIgnoreCase(args[1]) ? null : check.apply(args[1]);
        } catch (IllegalArgumentException e) {
            MESSAGES.error(sender, e.getMessage());
            return;
        }
        String owner = target.equals(sender) ? "your " : target.getName() + "'s ";
        String successMessage = (value == null ? "Cleared " : "Updated ") + owner + field + ".";
        report(sender, (target.equals(sender) ? save : saveOf).apply(target, value), successMessage, owner);
    }

    private void report(CommandSender sender, CompletableFuture<SaveResult> result, String successMessage,
                        String owner) {
        result.thenAccept(outcome -> {
            Runnable answer = () -> {
                switch (outcome) {
                    case SAVED -> MESSAGES.success(sender, successMessage);
                    case REFUSED -> MESSAGES.error(sender, "That cosmetic change was refused. "
                            + "The character may still be loading.");
                    case CHANGE_PENDING -> MESSAGES.error(sender,
                            "The last change is still being saved. Try again in a moment.");
                    case STORAGE_FAILED -> MESSAGES.error(sender,
                            "Could not save " + owner + field + ". Try again later.");
                }
            };
            if (sender instanceof Player player) {
                scheduler.runForEntity(player, answer);
            } else {
                answer.run();
            }
        });
    }
}
