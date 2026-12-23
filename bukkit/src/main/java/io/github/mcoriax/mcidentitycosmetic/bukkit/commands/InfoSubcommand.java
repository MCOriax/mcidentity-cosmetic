package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Objects;

import static io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.MESSAGES;

/**
 * {@code /cosmetic info}: reports the skin and aura the player is currently wearing.
 */
final class InfoSubcommand extends PlayerSubcommand {

    private final MCIdentityCosmeticService service;

    /**
     * @param service The runtime facade.
     */
    InfoSubcommand(MCIdentityCosmeticService service) {
        super("info", Permissions.INFO, "/cosmetic info", "show what you wear",
                "Only a player can inspect their cosmetics.");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    void execute(Player player, String[] args) {
        service.withActiveCosmetics(player, "You must be wearing a profession to inspect cosmetics.", cosmetics -> {
            MESSAGES.info(player, "Your cosmetics:");
            player.sendMessage(ChatColor.GRAY + "  Skin: " + ChatColor.WHITE
                    + (cosmetics.hasSkin() ? "equipped" : "none"));
            player.sendMessage(ChatColor.GRAY + "  Aura: " + ChatColor.WHITE
                    + (cosmetics.hasAura() ? Messages.plain(cosmetics.aura()) : "none"));
        });
    }
}
