package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

import static io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.MESSAGES;

/**
 * {@code /cosmetic info}: reports the skin and aura the player is currently wearing.
 */
final class InfoSubcommand extends TargetSubcommand {

    private final MCIdentityCosmeticService service;

    /**
     * @param service The runtime facade.
     */
    InfoSubcommand(MCIdentityCosmeticService service) {
        super("info", Permissions.INFO, "/cosmetic info", "show what you wear");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Player target = target(sender, args.length > 1 ? args[1] : null, Permissions.INFO_OTHERS);
        if (target == null) {
            return;
        }
        String owner = target.equals(sender) ? "Your" : target.getName() + "'s";
        service.readCosmetics(sender, target, cosmetics -> {
            MESSAGES.info(sender, owner + " cosmetics:");
            sender.sendMessage(ChatColor.GRAY + "  Skin: " + ChatColor.WHITE
                    + (cosmetics.hasSkin() ? "equipped" : "none"));
            sender.sendMessage(ChatColor.GRAY + "  Aura: " + ChatColor.WHITE
                    + (cosmetics.hasAura() ? Messages.plain(cosmetics.aura()) : "none"));
        });
    }
}
