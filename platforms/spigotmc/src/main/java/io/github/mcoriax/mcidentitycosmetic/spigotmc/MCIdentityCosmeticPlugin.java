package io.github.mcoriax.mcidentitycosmetic.spigotmc;

import io.github.mcoriax.mcidentitycosmetic.bukkit.AbstractMCIdentityCosmeticPlugin;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.BukkitPlatformScheduler;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.PlatformScheduler;

/**
 * SpigotMC entry point.
 * <p>
 * Installs the classic Bukkit scheduler; the rest of the bootstrap is inherited
 * from {@link AbstractMCIdentityCosmeticPlugin}.
 * </p>
 */
public class MCIdentityCosmeticPlugin extends AbstractMCIdentityCosmeticPlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new BukkitPlatformScheduler(this);
    }
}
