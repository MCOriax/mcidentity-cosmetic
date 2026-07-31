package io.github.mcoriax.mcidentitycosmetic.foliamc;

import io.github.mcoriax.mcidentitycosmetic.bukkit.AbstractMCIdentityCosmeticPlugin;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentitycosmetic.foliamc.scheduler.FoliaPlatformScheduler;

/**
 * Folia entry point.
 * <p>
 * Installs the region-aware Folia scheduler so database callbacks land on the
 * thread owning the player's region; the rest of the bootstrap is inherited from
 * {@link AbstractMCIdentityCosmeticPlugin}.
 * </p>
 */
public class MCIdentityCosmeticPlugin extends AbstractMCIdentityCosmeticPlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new FoliaPlatformScheduler(this);
    }
}
