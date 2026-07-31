package io.github.mcoriax.mcidentitycosmetic.papermc;

import io.github.mcoriax.mcidentitycosmetic.bukkit.AbstractMCIdentityCosmeticPlugin;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.BukkitPlatformScheduler;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.PlatformScheduler;

/**
 * PaperMC entry point.
 * <p>
 * Paper still ticks the whole world on a single main thread, so it shares the
 * classic Bukkit scheduler with SpigotMC; the rest of the bootstrap is inherited
 * from {@link AbstractMCIdentityCosmeticPlugin}.
 * </p>
 */
public class MCIdentityCosmeticPlugin extends AbstractMCIdentityCosmeticPlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new BukkitPlatformScheduler(this);
    }
}
