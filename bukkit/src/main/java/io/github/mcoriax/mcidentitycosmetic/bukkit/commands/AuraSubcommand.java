package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * {@code /cosmetic aura}: sets or clears the aura of the identity the player wears.
 */
final class AuraSubcommand extends SetCosmeticSubcommand {

    private final MCIdentityCosmeticService service;

    /**
     * @param service The runtime facade.
     */
    AuraSubcommand(MCIdentityCosmeticService service) {
        super("an aura", "aura");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public String permission() {
        return Permissions.AURA;
    }

    @Override
    public String usage() {
        return "/cosmetic aura <code|clear>";
    }

    @Override
    CompletableFuture<Boolean> save(Player player, String value) {
        return service.saveAura(player, value);
    }
}
