package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * {@code /cosmetic skin}: sets or clears the skin of the identity the player wears.
 */
final class SkinSubcommand extends SetCosmeticSubcommand {

    private final MCIdentityCosmeticService service;

    /**
     * @param service The runtime facade.
     */
    SkinSubcommand(MCIdentityCosmeticService service) {
        super("a skin", "skin");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public String permission() {
        return Permissions.SKIN;
    }

    @Override
    public String usage() {
        return "/cosmetic skin <texture_base64|clear>";
    }

    @Override
    CompletableFuture<Boolean> save(Player player, String value) {
        return service.saveSkin(player, value);
    }
}
