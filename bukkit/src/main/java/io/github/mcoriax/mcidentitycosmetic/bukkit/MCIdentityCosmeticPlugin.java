package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents.BukkitCosmeticToolPort;
import io.github.mcoriax.mcidentitycosmetic.bukkit.commands.MCIdentityCosmeticCommand;
import io.github.mcoriax.mcidentitycosmetic.bukkit.listeners.CosmeticGuiListener;
import io.github.mcoriax.mcidentitycosmetic.bukkit.storage.CosmeticStorage;
import io.github.mcoriax.mcidentitycosmetic.bukkit.tabcompleter.MCIdentityCosmeticTabCompleter;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.tools.GetMyCosmeticsTool;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * The plugin on every server: it owns the start and stop order.
 *
 * <p>Name no MCIdentity type in a field, a signature or a supertype here. This
 * class has to load on an MCIdentity that lacks them, to refuse it with a
 * readable message.</p>
 */
public class MCIdentityCosmeticPlugin extends JavaPlugin {

    /**
     * Lowest MCIdentity version this add-on runs on.
     */
    static final String MINIMUM_CORE_VERSION = "7.0.0";

    /**
     * An MCIdentity class that appeared in {@link #MINIMUM_CORE_VERSION}. Held as
     * a string so naming it never loads it.
     */
    private static final String CORE_CLASS = "io.github.mcoriax.mcidentity.common.IdentityServer";

    private volatile CosmeticStorage storage;

    /**
     * The {@code agents} block of config.yml, all {@code global} until enabled.
     */
    private volatile AgentsSettings agentsSettings = new AgentsSettings(null, null);

    @Override
    public void onEnable() {
        if (!supportedCore(getClassLoader())) {
            getLogger().severe("MCIdentity " + MINIMUM_CORE_VERSION + " or newer is required. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // A disabled plugin writes config.yml, which holds the switch, and nothing else.
        saveDefaultConfig();
        if (!getConfig().getBoolean("enable", false)) {
            getLogger().warning("Plugin is disabled in config.yml. No data files were generated. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        agentsSettings = AgentsConfig.read(getConfig());
        getLogger().info("AI agent model: " + (agentsSettings.globalModel(Modality.TEXT)
                ? "global (MCAgents)" : agentsSettings.model(Modality.TEXT)));

        MCIdentityProvider identity = getServer().getServicesManager().load(MCIdentityProvider.class);
        if (identity == null) {
            getLogger().severe("MCIdentity is not enabled. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        PlatformScheduler scheduler = PlatformSchedulers.create(this);
        storage = new CosmeticStorage(scheduler, getLogger());
        if (!storage.start(getConfig(), getDataFolder())) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        MCIdentityCosmeticProvider provider = storage.provider();
        MCIdentityCosmeticService service =
                new MCIdentityCosmeticService(this, scheduler, identity, provider);
        MCIdentityCosmeticCommand executor = new MCIdentityCosmeticCommand(scheduler, service);
        PluginCommand command = getCommand("cosmetic");
        command.setExecutor(executor);
        command.setTabCompleter(new MCIdentityCosmeticTabCompleter(executor.subcommands()));
        getServer().getPluginManager().registerEvents(new CosmeticGuiListener(), this);

        AgentServices.find(this).ifPresent(agents ->
                agents.registerCategory(GetMyCosmeticsTool.CATEGORY, GetMyCosmeticsTool.CATEGORY_DESCRIPTION));
        AgentServices.register(this, List.of(new GetMyCosmeticsTool(new BukkitCosmeticToolPort(this, service, provider))));

        getServer().getServicesManager().register(
                MCIdentityCosmeticProvider.class, provider, this, ServicePriority.Normal);

        getLogger().info("MCIdentityCosmeticPlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (storage != null) {
            storage.stop();
        }
        getLogger().info("MCIdentityCosmeticPlugin has been disabled!");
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

    /** {@return whether the storage has connected and created its table} */
    public boolean isStorageInitialized() {
        CosmeticStorage current = storage;
        return current != null && current.isInitialized();
    }

    /** {@return the {@code agents} block as written in config.yml} */
    public AgentsSettings getAgentsSettings() {
        return agentsSettings;
    }

    /** {@return the model this plugin's agent work runs on, blank when it is global and MCAgents has none} */
    public String getAgentsModel() {
        return agentsSettings.resolveModel(Modality.TEXT, AgentServices.find(this));
    }

    /** {@return the API key this plugin's agent work spends, blank when it is global and MCAgents has none} */
    public String getAgentsToken() {
        return agentsSettings.resolveToken(AgentServices.find(this));
    }
}
