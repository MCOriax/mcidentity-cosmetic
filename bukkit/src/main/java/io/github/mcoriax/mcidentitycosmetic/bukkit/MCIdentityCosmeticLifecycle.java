package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentCommands;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.agent.PlayerLookupTool;
import io.github.mcengine.mclibs.bukkit.log.PluginLogs;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcengine.mclibs.bukkit.settings.PluginSettings;
import io.github.mcengine.mclibs.bukkit.version.PluginVersions;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents.BukkitCosmeticToolPort;
import io.github.mcoriax.mcidentitycosmetic.bukkit.commands.MCIdentityCosmeticCommand;
import io.github.mcoriax.mcidentitycosmetic.bukkit.listeners.CosmeticGuiListener;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentitycosmetic.bukkit.storage.CosmeticStorage;
import io.github.mcoriax.mcidentitycosmetic.bukkit.tabcompleter.MCIdentityCosmeticTabCompleter;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.tools.CosmeticAdminTools;
import io.github.mcoriax.mcidentitycosmetic.tools.GetMyCosmeticsTool;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/**
 * The plugin on every server: it owns the start and stop order.
 *
 * <p>Name no MCIdentity type in a field, a signature or a supertype here. This
 * class has to load on an MCIdentity that lacks them, to refuse it with a
 * readable message.</p>
 */
final class MCIdentityCosmeticLifecycle {

    /**
     * Lowest MCIdentity version this add-on runs on.
     */
    static final String MINIMUM_CORE_VERSION = "10.0.0";

    /**
     * An MCIdentity class that appeared in {@link #MINIMUM_CORE_VERSION}. Held as
     * a string so naming it never loads it.
     */
    private static final String CORE_CLASS = "io.github.mcoriax.mcidentity.api.display.IdentityDisplay";

    private final JavaPlugin plugin;

    private CosmeticStorage storage;

    /**
     * @param plugin The plugin this starts and stops.
     */
    MCIdentityCosmeticLifecycle(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** Starts the plugin. */
    void start() {
        if (!supportedCore(plugin.getClass().getClassLoader())) {
            plugin.getLogger().severe("MCIdentity " + MINIMUM_CORE_VERSION + " or newer is required. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }

        PluginSettings.load(plugin, DefaultSettings.YAML);

        AgentAccess agents = AgentsConfig.access(plugin);
        plugin.getLogger().info("AI agent model: " + (agents.settings().globalModel(Modality.TEXT)
                ? "global (MCAgents)" : agents.settings().model(Modality.TEXT)));

        MCIdentityProvider identity = plugin.getServer().getServicesManager().load(MCIdentityProvider.class);
        if (identity == null) {
            plugin.getLogger().severe("MCIdentity is not enabled. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        PlatformScheduler scheduler = PlatformSchedulers.create(plugin);
        storage = new CosmeticStorage(scheduler, plugin.getLogger(), PluginLogs.of(plugin));
        if (!storage.start(plugin.getConfig(), plugin.getDataFolder(), agents)) {
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }

        MCIdentityCosmeticProvider provider = storage.provider();
        MCIdentityCosmeticService service =
                new MCIdentityCosmeticService(plugin, scheduler, identity, provider,
                        new PlayerAlerts(plugin, MCIdentityCosmeticService.MESSAGES));
        MCIdentityCosmeticCommand executor = new MCIdentityCosmeticCommand(scheduler, service);
        PluginCommand command = plugin.getCommand("cosmetic");
        command.setExecutor(executor);
        command.setTabCompleter(new MCIdentityCosmeticTabCompleter(executor.subcommands()));
        PluginVersions.enable(plugin, "cosmetic", Permissions.VERSION);
        AgentCommands.enable(plugin, "cosmetic", "mcoriax.mcidentity.cosmetic.command");
        PluginLogs.enable(plugin, "cosmetic", "mcoriax.mcidentity.cosmetic.command");
        plugin.getServer().getPluginManager().registerEvents(new CosmeticGuiListener(), plugin);

        AgentServices.find(plugin).ifPresent(agent ->
                agent.registerCategory(GetMyCosmeticsTool.CATEGORY, GetMyCosmeticsTool.CATEGORY_DESCRIPTION));
        BukkitCosmeticToolPort port = new BukkitCosmeticToolPort(plugin, storage::isInitialized, service, provider);
        List<AgentTool> tools = new ArrayList<>(CosmeticAdminTools.all(port));
        tools.add(new GetMyCosmeticsTool(port));
        tools.add(PlayerLookupTool.of(plugin.getServer(), "get_player_cosmetics",
                "Show what skin and aura one player wears.", GetMyCosmeticsTool.CATEGORY,
                "mcoriax.mcidentity.cosmetic.tool.get_player_cosmetics",
                player -> port.cosmetics(player).thenApply(GetMyCosmeticsTool::describe)));
        AgentServices.register(plugin, tools);

        plugin.getServer().getServicesManager().register(
                MCIdentityCosmeticProvider.class, provider, plugin, ServicePriority.Normal);

        plugin.getLogger().info("MCIdentityCosmeticPlugin has been enabled!");
    }

    /** Stops the plugin, also after a refused or failed start. */
    void stop() {
        plugin.getServer().getServicesManager().unregisterAll(plugin);
        if (storage != null) {
            storage.stop();
        }
        plugin.getLogger().info("MCIdentityCosmeticPlugin has been disabled!");
    }

    /**
     * Whether the installed MCIdentity has the classes this add-on uses.
     * @param loader The class loader to look them up in, normally this plugin's own.
     * @return False on an MCIdentity older than {@value #MINIMUM_CORE_VERSION}.
     */
    static boolean supportedCore(ClassLoader loader) {
        try {
            Class.forName(CORE_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }
}
