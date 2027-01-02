package io.github.mcoriax.mcidentitycosmetic.bukkit.tabcompleter;

import io.github.mcoriax.mcidentitycosmetic.bukkit.commands.CosmeticSubcommand;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tab completion for {@code /cosmetic}.
 *
 * <p>Suggestions are filtered by permission, so a player is never offered a
 * subcommand they would only be refused. That is a usability choice rather than
 * a security one — the command itself re-checks the same node, because tab
 * completion is a hint and never the thing enforcing access.</p>
 */
public final class MCIdentityCosmeticTabCompleter implements TabCompleter {

    /**
     * The subcommands {@code /cosmetic} dispatches to.
     */
    private final List<CosmeticSubcommand> subcommands;

    /**
     * @param subcommands The subcommands {@code /cosmetic} dispatches to.
     */
    public MCIdentityCosmeticTabCompleter(List<CosmeticSubcommand> subcommands) {
        this.subcommands = List.copyOf(subcommands);
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> subCommands = new ArrayList<>();
            for (CosmeticSubcommand subcommand : subcommands) {
                if (!subcommand.name().isEmpty() && Permissions.has(sender, subcommand.permission())) {
                    subCommands.add(subcommand.name());
                }
            }
            return matching(subCommands, args[0]);
        }

        CosmeticSubcommand target = args.length == 2 ? find(args[0]) : null;
        if (target != null
                && (target.name().equals("skin") || target.name().equals("aura"))
                && Permissions.has(sender, target.permission())) {
            // "clear" is the only value worth suggesting; a texture blob or an
            // aura code is free-form and could not be usefully completed.
            return matching(List.of("clear"), args[1]);
        }

        // Null makes the server complete player names.
        if (args.length == 2 && args[0].equalsIgnoreCase("info") && Permissions.has(sender, Permissions.INFO_OTHERS)
                || args.length == 3 && args[0].equalsIgnoreCase("skin") && Permissions.has(sender, Permissions.SKIN_OTHERS)
                || args.length == 3 && args[0].equalsIgnoreCase("aura") && Permissions.has(sender, Permissions.AURA_OTHERS)) {
            return null;
        }
        return List.of();
    }

    /**
     * Finds a named subcommand.
     * @param name The name typed, any case.
     * @return The subcommand, or null when none has that name.
     */
    private CosmeticSubcommand find(String name) {
        for (CosmeticSubcommand subcommand : subcommands) {
            if (subcommand.name().equalsIgnoreCase(name)) {
                return subcommand;
            }
        }
        return null;
    }

    /**
     * Filters candidates by the prefix typed so far, ignoring case.
     *
     * @param candidates The possible completions.
     * @param typed      What the sender has typed for this argument.
     * @return The matching completions.
     */
    private static List<String> matching(List<String> candidates, String typed) {
        String prefix = typed == null ? "" : typed.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String candidate : candidates) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                matches.add(candidate);
            }
        }
        return matches;
    }
}
