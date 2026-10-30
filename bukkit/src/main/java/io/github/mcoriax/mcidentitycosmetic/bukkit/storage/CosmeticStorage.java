package io.github.mcoriax.mcidentitycosmetic.bukkit.storage;

import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformTask;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticManager;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

/**
 * Creates the configured storage backend, installs it as the provider, and
 * keeps retrying the schema creation until one attempt succeeds.
 *
 * <p>The ticker keeps retrying so a briefly unreachable database only delays
 * startup instead of leaving the plugin half-initialized.</p>
 */
public final class CosmeticStorage {

    /**
     * Milliseconds between storage initialization retries.
     */
    private static final long STORAGE_RETRY_PERIOD_MILLIS = 10_000L;

    private final Logger logger;

    /**
     * Whether the schema has been created successfully since enable.
     */
    private volatile boolean initialized;

    /**
     * Guards against overlapping initialization attempts when one is still
     * waiting on the database while the retry ticker fires again.
     */
    private final AtomicBoolean attemptInFlight = new AtomicBoolean();

    /**
     * The retry ticker driving initialization attempts until one succeeds.
     */
    private volatile PlatformTask retryTask;

    /**
     * @param logger The plugin logger.
     */
    public CosmeticStorage(Logger logger) {
        this.logger = logger;
    }

    /**
     * Whether the schema has been created successfully.
     * @return True once storage initialization has completed.
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Creates the backend named by {@code type}, installs it as the provider,
     * and starts the schema initialization retry ticker. The first attempt runs
     * immediately.
     *
     * @param type The configured database type.
     * @param options The backend's connection settings.
     * @return True when a backend was created; false when the type is unknown
     *         and the plugin cannot continue.
     */
    public boolean start(String type, Map<String, Object> options) {
        IMCIdentityCosmeticDB database;
        try {
            database = MCIdentityCosmeticManager.createDatabase(type, options);
        } catch (IllegalArgumentException e) {
            logger.severe(e.getMessage()
                    + " (supported: sqlite, mysql, postgresql, mongodb, central). Disabling...");
            return false;
        }
        new MCIdentityCosmeticProvider(database);

        retryTask = Schedulers.runAsyncAtFixedRate(
                () -> attemptInitialization(database, type),
                STORAGE_RETRY_PERIOD_MILLIS, STORAGE_RETRY_PERIOD_MILLIS);
        attemptInitialization(database, type);
        return true;
    }

    /**
     * Cancels the retry ticker and shuts the installed backend down.
     */
    public void stop() {
        cancelRetryTask();
        if (MCIdentityCosmeticProvider.hasDatabase()) {
            MCIdentityCosmeticProvider.instance.shutdown();
        }
    }

    /**
     * Runs one schema initialization attempt, skipping while storage is already
     * initialized or a previous attempt is still in flight.
     * @param database The storage backend to initialize.
     * @param type The configured database type, used in log messages.
     */
    private void attemptInitialization(IMCIdentityCosmeticDB database, String type) {
        if (initialized || !attemptInFlight.compareAndSet(false, true)) {
            return;
        }
        database.initializeSchema().whenComplete((ignored, error) -> {
            attemptInFlight.set(false);
            if (error == null) {
                initialized = true;
                cancelRetryTask();
                logger.info("Connected to " + type + " storage and created the cosmetic schema");
            } else {
                logger.warning("Failed to initialize the " + type + " storage: "
                        + error.getMessage() + ". Retrying in 10 seconds...");
            }
        });
    }

    /**
     * Cancels the retry ticker if it is still armed.
     */
    private void cancelRetryTask() {
        PlatformTask task = retryTask;
        if (task != null) {
            task.cancel();
            retryTask = null;
        }
    }
}
