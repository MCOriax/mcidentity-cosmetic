package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentitycosmetic.bukkit.tabcompleter.MCIdentityCosmeticTabCompleter;
import io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents.BukkitCosmeticToolPort;
import io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents.MCAgentsToolRegistrar;
import io.github.mcoriax.mcidentitycosmetic.bukkit.commands.MCIdentityCosmeticCommand;
import io.github.mcoriax.mcidentitycosmetic.bukkit.config.AgentsSettings;
import io.github.mcoriax.mcidentitycosmetic.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentitycosmetic.bukkit.config.MCAgentsGlobal;
import io.github.mcoriax.mcidentitycosmetic.bukkit.identity.MCIdentityProfessionSource;
import io.github.mcoriax.mcidentitycosmetic.bukkit.listeners.CosmeticGuiListener;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.bukkit.storage.CosmeticStorage;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.tools.GetMyCosmeticsTool;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Optional;

/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * The enable/disable lifecycle, config loading, hard dependency verification,
 * and storage wiring are identical across SpigotMC, PaperMC, and Folia. Each
 * platform module supplies only its scheduler via {@link #createScheduler()} and
 * extends this class with a concrete entry point.
 * </p>
 * <p>
 * Cosmetics are the skin and aura equipped on a player. They are stored in
 * this plugin's own database rather than on an item, because an equipped
 * cosmetic has to survive a relog and follow the player that wears it.
 * </p>
 */
public abstract class AbstractMCIdentityCosmeticPlugin extends JavaPlugin {

    /**
     * Name of the core MCIdentity plugin this add-on extends.
     */
    public static final String CORE_PLUGIN_NAME = "MCIdentity";

    /**
     * Lowest core plugin version this add-on can run on.
     *
     * <p>MCIdentity 5.0.0 is the first release where a player wears one
     * profession and owns their data by their own UUID, and it exports the
     * scheduler types ({@code PlatformScheduler}, {@code PlatformTask},
     * {@code BukkitPlatformScheduler}) this add-on shares with the core. An
     * older core lacks them, so the add-on refuses to enable rather than
     * failing later.</p>
     */
    public static final String MINIMUM_CORE_VERSION = "5.0.0";

    /**
     * The core class whose presence proves the shared scheduler types exist.
     * Held as a string so naming it never loads it.
     */
    private static final String CORE_SCHEDULER_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler";

    /**
     * The core class whose presence proves profession wearing (MCIdentity
     * 5.0.0), where cosmetics belong to the player's own UUID. It lives in
     * the core's bukkit module, the one this add-on compiles against.
     */
    private static final String CORE_PROFESSION_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.profession.ProfessionWearing";

    /**
     * The storage backend and its schema initialization, created on enable.
     */
    private volatile CosmeticStorage storage;

    /**
     * The runtime facade shared by the listener and the command.
     */
    private MCIdentityCosmeticService service;

    /**
     * The {@code agents} block of {@code config.yml}, read on enable; both
     * values {@value AgentsSettings#GLOBAL} until then.
     */
    private volatile AgentsSettings agentsSettings = new AgentsSettings(null, null);

    /**
     * Gets the {@code agents} block as configured, with {@code global} values
     * left unresolved.
     * @return The agents settings read on enable.
     */
    public AgentsSettings getAgentsSettings() {
        return agentsSettings;
    }

    /**
     * Gets the AI model this plugin's agent work runs on: {@code agents.text},
     * or MCAgents' own when it is {@code global}.
     * @return The model id, blank when it is global and MCAgents has none.
     */
    public String getAgentsModel() {
        return agentsSettings.resolveModel(AgentsSettings.Modality.TEXT, new MCAgentsGlobal());
    }

    /**
     * Gets the OpenRouter API key this plugin's agent work runs on:
     * {@code agents.token}, or MCAgents' own when it is {@code global}.
     * @return The key, blank when it is global and MCAgents has none.
     */
    public String getAgentsToken() {
        return agentsSettings.resolveToken(new MCAgentsGlobal());
    }

    /**
     * Supplies the platform specific scheduler installed during {@link #onEnable()}.
     * @return the scheduler implementation for this platform.
     */
    protected abstract PlatformScheduler createScheduler();

    /**
     * Gets the runtime facade.
     * @return The service, or null when the plugin failed to enable.
     */
    public MCIdentityCosmeticService getCosmeticService() {
        return service;
    }

    /**
     * Whether the schema has been created successfully.
     * @return True once storage initialization has completed.
     */
    public boolean isStorageInitialized() {
        CosmeticStorage current = storage;
        return current != null && current.isInitialized();
    }

    @Override
    public void onEnable() {
        if (!coreSchedulerAvailable(getClassLoader())) {
            getLogger().severe(CORE_PLUGIN_NAME + " " + MINIMUM_CORE_VERSION + " or newer is required:"
                    + " the installed " + CORE_PLUGIN_NAME + " does not export the shared scheduler."
                    + " Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        Schedulers.set(createScheduler());

        // Only config.yml is written up front, because the enable flag lives in
        // it and the admin needs the file to toggle the plugin on. The SQLite
        // database file is created later, so a disabled plugin never litters the
        // data folder.
        saveDefaultConfig();

        if (!getConfig().getBoolean("enable", false)) {
            getLogger().warning("Plugin is disabled in config.yml. No data files were generated. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        agentsSettings = AgentsSettings.read(getConfig());
        getLogger().info("AI agent model: " + (agentsSettings.globalModel(AgentsSettings.Modality.TEXT)
                ? "global (MCAgents)" : agentsSettings.model(AgentsSettings.Modality.TEXT)));

        Plugin corePlugin = getServer().getPluginManager().getPlugin(CORE_PLUGIN_NAME);
        if (corePlugin == null) {
            getLogger().severe("Required plugin " + CORE_PLUGIN_NAME + " was not found. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        Optional<MCIdentityProfessionSource> professionSource = MCIdentityProfessionSource.resolve(this, corePlugin);
        if (professionSource.isEmpty()) {
            getLogger().severe("Cannot resolve the worn profession without MCIdentity. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        String databaseType = getConfig().getString("database.type", "sqlite");
        storage = new CosmeticStorage(getLogger());
        if (!storage.start(databaseType, DatabaseOptions.read(getConfig(), databaseType, getDataFolder()))) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        service = new MCIdentityCosmeticService(this, MCIdentityCosmeticProvider.instance, professionSource.get());

        MCIdentityCosmeticCommand command = new MCIdentityCosmeticCommand(this, service);
        getCommand("cosmetic").setExecutor(command);
        getCommand("cosmetic").setTabCompleter(new MCIdentityCosmeticTabCompleter(command.subcommands()));
        getServer().getPluginManager().registerEvents(new CosmeticGuiListener(service), this);

        // MCAgents is optional: offer it the read-only player tools when it is
        // installed, and carry on silently without them when it is not.
        MCAgentsToolRegistrar.register(this, List.of(
                new GetMyCosmeticsTool(new BukkitCosmeticToolPort(this, service))));

        getLogger().info("MCIdentityCosmeticPlugin has been enabled!");
    }

    /**
     * Whether the core plugin visible to the given class loader exports the
     * scheduler types this add-on shares with it, and wears professions.
     *
     * @param loader The class loader to probe, normally this plugin's own.
     * @return True when {@code PlatformScheduler} and
     *         {@code ProfessionWearing} can be found, false on a core
     *         older than {@value #MINIMUM_CORE_VERSION}.
     */
    static boolean coreSchedulerAvailable(ClassLoader loader) {
        try {
            Class.forName(CORE_SCHEDULER_CLASS, false, loader);
            Class.forName(CORE_PROFESSION_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    @Override
    public void onDisable() {
        CosmeticStorage current = storage;
        if (current != null) {
            current.stop();
        }
        service = null;
        getLogger().info("MCIdentityCosmeticPlugin has been disabled!");
    }
}
