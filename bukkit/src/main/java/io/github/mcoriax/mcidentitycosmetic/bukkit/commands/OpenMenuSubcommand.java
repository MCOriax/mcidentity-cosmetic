package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.gui.OpenCosmeticGui;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.entity.Player;

import java.util.Objects;

/**
 * The bare {@code /cosmetic}: opens the cosmetic menu.
 */
final class OpenMenuSubcommand extends PlayerSubcommand {

    private final MCIdentityCosmeticService service;

    /**
     * @param service The runtime facade.
     */
    OpenMenuSubcommand(MCIdentityCosmeticService service) {
        super("", Permissions.USE, "/cosmetic", "open the cosmetic menu",
                "Only a player can open the cosmetic menu.");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    void execute(Player player, String[] args) {
        OpenCosmeticGui.execute(service, player);
    }
}
