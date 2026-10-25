package io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentitycosmetic.tools.GetMyCosmeticsTool;
import io.github.mcoriax.mcidentitycosmetic.tools.MCAgentsToolAdapter;
import io.github.mcoriax.mcidentitycosmetic.tools.PluginTool;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.List;
import java.util.logging.Logger;

/**
 * Offers this plugin's AI tools to MCAgents when MCAgents is installed.
 *
 * <p>MCAgents is optional. Absent, this logs one info line and does nothing
 * else. Present, it reads the provider off the MCAgents plugin, loads
 * {@code AITool} from MCAgents' own class loader, and registers one proxy per
 * tool — all by reflection, so this jar needs no MCAgents artifact to build.
 * Any reflective failure logs a single warning and the plugin carries on
 * without the tools.</p>
 */
public final class MCAgentsToolRegistrar {

    /**
     * The name MCAgents registers itself under.
     */
    public static final String MCAGENTS_PLUGIN_NAME = "MCAgents";

    /**
     * The category id and description offered to MCAgents for these tools.
     */
    private static final String CATEGORY_DESCRIPTION =
            "Tools that report the skin and aura the player's active identity wears.";

    private MCAgentsToolRegistrar() {
    }

    /**
     * Registers the given tools with MCAgents, if it is installed and enabled.
     *
     * <p>Call on enable, after the cosmetic service is ready.</p>
     *
     * @param plugin This plugin, for its server and logger.
     * @param tools  The tools to offer.
     * @return How many tools were registered.
     */
    public static int register(Plugin plugin, List<PluginTool> tools) {
        Logger logger = plugin.getLogger();
        Plugin mcagents = plugin.getServer().getPluginManager().getPlugin(MCAGENTS_PLUGIN_NAME);
        if (mcagents == null || !mcagents.isEnabled()) {
            logger.info(MCAGENTS_PLUGIN_NAME + " is not installed; its AI tools are not offered.");
            return 0;
        }

        try {
            Object provider = mcagents.getClass().getMethod("getProvider").invoke(mcagents);
            if (provider == null) {
                throw new IllegalStateException(MCAGENTS_PLUGIN_NAME + " has no provider");
            }
            Class<?> aiTool = MCAgentsToolAdapter.loadAiToolInterface(mcagents.getClass().getClassLoader());
            Method registerTool = provider.getClass().getMethod("registerTool", aiTool);
            registerCategory(provider);

            for (PluginTool tool : tools) {
                registerTool.invoke(provider, MCAgentsToolAdapter.create(aiTool, tool));
            }
            logger.info("Registered " + tools.size() + " AI tool(s) with " + MCAGENTS_PLUGIN_NAME + ".");
            return tools.size();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            logger.warning("Could not register AI tools with " + MCAGENTS_PLUGIN_NAME + " ("
                    + e.getClass().getSimpleName() + ": " + e.getMessage()
                    + "). The installed version may be incompatible; continuing without them.");
            return 0;
        }
    }

    /**
     * Offers the tools' category so the AI can find them. MCAgents keeps an
     * existing category untouched; a version without the method is skipped.
     * @param provider The MCAgents provider.
     * @throws ReflectiveOperationException when the call itself fails.
     */
    private static void registerCategory(Object provider) throws ReflectiveOperationException {
        Method registerCategory;
        try {
            registerCategory = provider.getClass().getMethod("registerCategory", String.class, String.class);
        } catch (NoSuchMethodException e) {
            return;
        }
        registerCategory.invoke(provider, GetMyCosmeticsTool.CATEGORY, CATEGORY_DESCRIPTION);
    }
}
