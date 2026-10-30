package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformTask;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.bukkit.tabcompleter.MCIdentityCosmeticTabCompleter;
import io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents.BukkitCosmeticToolPort;
import io.github.mcoriax.mcidentitycosmetic.bukkit.bridge.mcagents.MCAgentsToolRegistrar;
import io.github.mcoriax.mcidentitycosmetic.bukkit.commands.MCIdentityCosmeticCommand;
import io.github.mcoriax.mcidentitycosmetic.bukkit.config.AgentsSettings;
import io.github.mcoriax.mcidentitycosmetic.bukkit.config.MCAgentsGlobal;
import io.github.mcoriax.mcidentitycosmetic.bukkit.identity.MCIdentityBridge;
import io.github.mcoriax.mcidentitycosmetic.bukkit.listeners.CosmeticGuiListener;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticManager;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.tools.GetMyCosmeticsTool;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * The enable/disable lifecycle, config loading, hard dependency verification,
 * and storage wiring are identical across SpigotMC, PaperMC, and Folia. Each
 * platform module supplies only its scheduler via {@link #createScheduler()} and
 * extends this class with a concrete entry point.
 * </p>
 * <p>
 * Cosmetics are the skin and aura equipped on an identity. They are stored in
 * this plugin's own database rather than on an item, because an equipped
 * cosmetic has to survive a relog and follow the identity that wears it.
 * </p>
 */
public abstract class AbstractMCIdentityCosmeticPlugin extends JavaPlugin {

    /**
     * Name of the core identity plugin this add-on extends.
     */
    public static final String CORE_PLUGIN_NAME = "MCIdentity";

    /**
     * Lowest core plugin version this add-on can run on.
     *
     * <p>MCIdentity 4.2.0 is the first release that exports the scheduler types
     * ({@code PlatformScheduler}, {@code PlatformTask},
     * {@code BukkitPlatformScheduler}) this add-on shares with the core instead
     * of carrying its own copies. An older core lacks them, so the add-on refuses
     * to enable rather than failing later with a class-loading error.</p>
     */
    public static final String MINIMUM_CORE_VERSION = "4.2.0";

    /**
     * The core class whose presence proves the shared scheduler types exist.
     * Held as a string so naming it never loads it.
     */
    private static final String CORE_SCHEDULER_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler";

    /**
     * Milliseconds between storage initialization retries.
     */
    private static final long STORAGE_RETRY_PERIOD_MILLIS = 10_000L;

    /**
     * Whether the schema has been created successfully since enable.
     */
    private volatile boolean storageInitialized;

    /**
     * Guards against overlapping initialization attempts when one is still
     * waiting on the database while the retry ticker fires again.
     */
    private final AtomicBoolean storageInitAttemptInFlight = new AtomicBoolean();

    /**
     * The retry ticker driving initialization attempts until one succeeds.
     */
    private volatile PlatformTask storageRetryTask;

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
        return storageInitialized;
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
        Optional<MCIdentityBridge> identitySource = MCIdentityBridge.resolve(this, corePlugin);
        if (identitySource.isEmpty()) {
            getLogger().severe("Cannot resolve the active identity without MCIdentity. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        if (!setupDatabase()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        service = new MCIdentityCosmeticService(this, MCIdentityCosmeticProvider.instance, identitySource.get());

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
     * Creates the storage backend named by {@code database.type} and starts the
     * schema initialization retry ticker.
     *
     * @return True when a backend was created; false when the configured type is
     *         unknown and the plugin cannot continue.
     */
    private boolean setupDatabase() {
        String type = getConfig().getString("database.type", "sqlite");

        IMCIdentityCosmeticDB database;
        try {
            database = MCIdentityCosmeticManager.createDatabase(type, databaseOptions(type));
        } catch (IllegalArgumentException e) {
            getLogger().severe(e.getMessage()
                    + " (supported: sqlite, mysql, postgresql, mongodb, central). Disabling...");
            return false;
        }
        new MCIdentityCosmeticProvider(database);

        // The ticker keeps retrying until one attempt succeeds, so a briefly
        // unreachable database only delays startup instead of leaving the plugin
        // half-initialized. The first attempt runs immediately.
        storageRetryTask = Schedulers.runAsyncAtFixedRate(
                () -> attemptStorageInitialization(database, type),
                STORAGE_RETRY_PERIOD_MILLIS, STORAGE_RETRY_PERIOD_MILLIS);
        attemptStorageInitialization(database, type);
        return true;
    }

    /**
     * Runs one schema initialization attempt, skipping while storage is already
     * initialized or a previous attempt is still in flight.
     * @param database The storage backend to initialize.
     * @param type The configured database type, used in log messages.
     */
    private void attemptStorageInitialization(IMCIdentityCosmeticDB database, String type) {
        if (storageInitialized || !storageInitAttemptInFlight.compareAndSet(false, true)) {
            return;
        }
        database.initializeSchema().whenComplete((ignored, error) -> {
            storageInitAttemptInFlight.set(false);
            if (error == null) {
                storageInitialized = true;
                cancelStorageRetryTask();
                getLogger().info("Connected to " + type + " storage and created the cosmetic schema");
            } else {
                getLogger().warning("Failed to initialize the " + type + " storage: "
                        + error.getMessage() + ". Retrying in 10 seconds...");
            }
        });
    }

    /**
     * Cancels the storage initialization retry ticker if it is still armed.
     */
    private void cancelStorageRetryTask() {
        PlatformTask task = storageRetryTask;
        if (task != null) {
            task.cancel();
            storageRetryTask = null;
        }
    }

    /**
     * Collects the connection settings of the selected database type.
     * @param type The configured database type.
     * @return The connection settings passed to the backend factory.
     */
    private Map<String, Object> databaseOptions(String type) {
        String normalized = type == null ? "" : type.trim().toLowerCase();
        String sectionPath = switch (normalized) {
            case "central", "central_server" -> "central_server";
            case "postgres" -> "database.postgresql";
            case "mongo" -> "database.mongodb";
            case "mariadb" -> "database.mysql";
            default -> "database." + normalized;
        };

        ConfigurationSection section = getConfig().getConfigurationSection(sectionPath);
        Map<String, Object> options = section != null
                ? new HashMap<>(section.getValues(false)) : new HashMap<>();

        if (normalized.equals("sqlite") || normalized.isEmpty()) {
            // The configured file name is relative to the plugin data folder.
            if (!getDataFolder().exists()) {
                getDataFolder().mkdirs();
            }
            String fileName = options.getOrDefault("file", "mcidentitycosmetic.db").toString();
            options.put("file", new File(getDataFolder(), fileName).getAbsolutePath());
        }
        return options;
    }

    /**
     * Whether the core plugin visible to the given class loader exports the
     * scheduler types this add-on shares with it.
     *
     * @param loader The class loader to probe, normally this plugin's own.
     * @return True when {@code PlatformScheduler} can be found, false on a core
     *         older than {@value #MINIMUM_CORE_VERSION}.
     */
    static boolean coreSchedulerAvailable(ClassLoader loader) {
        try {
            Class.forName(CORE_SCHEDULER_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    @Override
    public void onDisable() {
        cancelStorageRetryTask();
        if (MCIdentityCosmeticProvider.hasDatabase()) {
            MCIdentityCosmeticProvider.instance.shutdown();
        }
        service = null;
        getLogger().info("MCIdentityCosmeticPlugin has been disabled!");
    }
}
