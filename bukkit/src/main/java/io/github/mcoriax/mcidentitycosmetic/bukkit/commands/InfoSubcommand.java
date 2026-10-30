package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Objects;

/**
 * {@code /cosmetic info}: reports what the wearer's identity is currently wearing.
 */
final class InfoSubcommand extends PlayerSubcommand {

    private final MCIdentityCosmeticService service;

    /**
     * @param service The runtime facade.
     */
    InfoSubcommand(MCIdentityCosmeticService service) {
        super("info", Permissions.INFO, "/cosmetic info", "show what your identity wears",
                "Only a player can inspect their cosmetics.");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    void execute(Player player, String[] args) {
        service.withActiveCosmetics(player, "You must be wearing an identity to inspect cosmetics.", cosmetics -> {
            Messages.info(player, "Cosmetics worn by your active identity:");
            player.sendMessage(ChatColor.GRAY + "  Skin: " + ChatColor.WHITE
                    + (cosmetics.hasSkin() ? "equipped" : "none"));
            player.sendMessage(ChatColor.GRAY + "  Aura: " + ChatColor.WHITE
                    + (cosmetics.hasAura() ? Messages.sanitize(cosmetics.aura()) : "none"));
        });
    }
}
