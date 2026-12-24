package io.github.mcoriax.mcidentitycosmetic.bukkit.storage;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticManager;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.util.logging.Logger;

/**
 * The life of the storage backend: it creates the one config.yml names, publishes
 * it as the provider, connects it, and closes it.
 */
public final class CosmeticStorage {

    private final PlatformScheduler scheduler;
    private final Logger logger;
    private IMCIdentityCosmeticDB database;
    private MCIdentityCosmeticProvider provider;
    private volatile StorageRetry connection;

    /**
     * @param scheduler Repeats failed connection attempts.
     * @param logger    The plugin logger.
     */
    public CosmeticStorage(PlatformScheduler scheduler, Logger logger) {
        this.scheduler = scheduler;
        this.logger = logger;
    }

    /**
     * Creates the backend and starts connecting, until an attempt succeeds.
     * @param config     The root of config.yml.
     * @param dataFolder The plugin's data folder, which holds the SQLite file.
     * @param agents     What the agent work of the plugin runs on.
     * @return False when config.yml names no usable backend.
     */
    public boolean start(ConfigurationSection config, File dataFolder, AgentAccess agents) {
        String type = config.getString("database.type", "sqlite");
        try {
            database = MCIdentityCosmeticManager.createDatabase(type,
                    DatabaseOptions.read(config, dataFolder, type, "mcidentitycosmetic.db"));
        } catch (IllegalArgumentException e) {
            logger.severe(e.getMessage()
                    + " (supported: sqlite, mysql, postgresql, mongodb, central). Disabling...");
            return false;
        }
        provider = new MCIdentityCosmeticProvider(database, agents);
        connection = new StorageRetry(scheduler, logger, type, "created the cosmetic schema",
                database::initializeSchema);
        connection.start();
        return true;
    }

    /**
     * The API over the started storage.
     * @return The provider, or null before {@code start} succeeded.
     */
    public MCIdentityCosmeticProvider provider() {
        return provider;
    }

    /** {@return whether the storage has connected and created its table} */
    public boolean isInitialized() {
        StorageRetry current = connection;
        return current != null && current.isInitialized();
    }

    /** Stops connecting and closes the backend. */
    public void stop() {
        if (connection != null) {
            connection.stop();
            database.shutdown();
        }
    }
}
