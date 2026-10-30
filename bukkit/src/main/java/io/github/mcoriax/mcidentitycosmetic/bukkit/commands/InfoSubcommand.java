package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcoriax.mcidentitycosmetic.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

/**
 * {@code /cosmetic info}: reports what the wearer's identity is currently wearing.
 */
final class InfoSubcommand implements CosmeticSubcommand {

    private final MCIdentityCosmeticService service;

    /**
     * @param service The runtime facade.
     */
    InfoSubcommand(MCIdentityCosmeticService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public String name() {
        return "info";
    }

    @Override
    public String permission() {
        return Permissions.INFO;
    }

    @Override
    public String usage() {
        return "/cosmetic info";
    }

    @Override
    public String description() {
        return "show what your identity wears";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can inspect their cosmetics.");
            return;
        }
        ActiveIdentity identity = service.activeIdentity(player).orElse(null);
        if (identity == null) {
            Messages.error(player, "You must be wearing an identity to inspect cosmetics.");
            return;
        }

        service.provider().getCosmetics(identity.identityUuid()).thenAccept(cosmetics ->
                Schedulers.runForEntity(player, () -> {
                    Messages.info(player, "Cosmetics worn by your active identity:");
                    player.sendMessage(ChatColor.GRAY + "  Skin: " + ChatColor.WHITE
                            + (cosmetics.hasSkin() ? "equipped" : "none"));
                    player.sendMessage(ChatColor.GRAY + "  Aura: " + ChatColor.WHITE
                            + (cosmetics.hasAura() ? Messages.sanitize(cosmetics.aura()) : "none"));
                }, null));
    }
}
