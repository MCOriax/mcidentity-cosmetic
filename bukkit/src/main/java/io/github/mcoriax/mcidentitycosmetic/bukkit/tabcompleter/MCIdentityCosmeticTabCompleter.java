package io.github.mcoriax.mcidentitycosmetic.bukkit.tabcompleter;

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

    /** {@inheritDoc} */
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> subCommands = new ArrayList<>();
            if (sender.hasPermission(Permissions.INFO)) {
                subCommands.add("info");
            }
            if (sender.hasPermission(Permissions.SKIN)) {
                subCommands.add("skin");
            }
            if (sender.hasPermission(Permissions.AURA)) {
                subCommands.add("aura");
            }
            return matching(subCommands, args[0]);
        }

        if (args.length == 2
                && (args[0].equalsIgnoreCase("skin") || args[0].equalsIgnoreCase("aura"))
                && sender.hasPermission(Permissions.SKIN)) {
            // "clear" is the only value worth suggesting; a texture blob or an
            // aura code is free-form and could not be usefully completed.
            return matching(List.of("clear"), args[1]);
        }

        return List.of();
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
