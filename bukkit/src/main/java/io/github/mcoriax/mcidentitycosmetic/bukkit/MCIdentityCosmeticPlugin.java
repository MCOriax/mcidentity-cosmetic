package io.github.mcoriax.mcidentitycosmetic.bukkit;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * The class the server loads. It only hands the server's calls to {@link MCIdentityCosmeticLifecycle};
 * the API of the plugin is {@code MCIdentityCosmeticProvider}.
 */
public final class MCIdentityCosmeticPlugin extends JavaPlugin {

    private MCIdentityCosmeticLifecycle lifecycle;

    @Override
    public void onEnable() {
        lifecycle = new MCIdentityCosmeticLifecycle(this);
        lifecycle.start();
    }

    @Override
    public void onDisable() {
        lifecycle.stop();
    }
}
