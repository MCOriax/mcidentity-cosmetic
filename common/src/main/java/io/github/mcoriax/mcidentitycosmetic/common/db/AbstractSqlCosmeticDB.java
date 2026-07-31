package io.github.mcoriax.mcidentitycosmetic.common.db;

import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Base class for JDBC-backed {@link IMCIdentityCosmeticDB} implementations.
 *
 * <p>All query logic shared by the SQLite, MySQL, and PostgreSQL backends lives
 * here; concrete subclasses supply only their connection and the upsert whose
 * syntax genuinely differs. Every operation runs asynchronously on a dedicated
 * daemon executor and opens a short-lived connection, so no external connection
 * pool is required and the game thread is never blocked.</p>
 *
 * <p>Failure semantics: reads resolve to {@link Cosmetics#NONE} after logging
 * and writes complete normally after logging, while {@link #initializeSchema()}
 * completes exceptionally so callers can retry.</p>
 */
public abstract class AbstractSqlCosmeticDB implements IMCIdentityCosmeticDB {

    /**
     * Logger for connection and statement failures.
     */
    private static final Logger LOGGER = Logger.getLogger(AbstractSqlCosmeticDB.class.getName());

    /**
     * The only column names this class will ever interpolate into SQL.
     *
     * <p>A column name cannot be a bound parameter, so the upsert has to build
     * it into the statement. Restricting it to this frozen set is what keeps
     * that safe — nothing outside these two constants can ever reach the
     * statement text.</p>
     */
    private static final Set<String> COLUMNS = Set.of("skin", "aura");

    /**
     * Dedicated executor running every database operation off the game thread.
     */
    private final ExecutorService executor;

    /**
     * Creates the backend with its own asynchronous executor.
     * @param poolSize The number of worker threads. SQLite must use 1 so file
     *                 writes never contend; client-server databases may use more.
     * @param poolName The base name given to the worker threads.
     */
    protected AbstractSqlCosmeticDB(int poolSize, String poolName) {
        AtomicInteger counter = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(poolSize, runnable -> {
            Thread thread = new Thread(runnable, poolName + "-" + counter.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Opens a new connection to the database.
     * @return The open connection; the caller closes it after the operation.
     * @throws SQLException If the connection cannot be established.
     */
    protected abstract Connection openConnection() throws SQLException;

    /**
     * Registers a JDBC driver class, logging a warning when it is missing so
     * misconfigured servers get an actionable message instead of a later
     * "no suitable driver" failure.
     * @param driverClassName The fully qualified driver class name.
     */
    protected static void loadDriver(String driverClassName) {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            LOGGER.warning("JDBC driver " + driverClassName
                    + " is not on the classpath; database calls will fail until it is provided");
        }
    }

    // --- Dialect hooks ---

    /**
     * Supplies the ordered DDL statements creating this plugin's schema.
     * @return The dialect-specific schema statements.
     */
    protected abstract String[] schemaStatements();

    /**
     * Decides whether a schema statement failure may be ignored.
     * @param e The schema failure.
     * @return True when initialization should continue past the failure.
     */
    protected boolean isIgnorableSchemaError(SQLException e) {
        return false;
    }

    /**
     * Supplies the single-column upsert with (identity_uuid, value) parameters.
     * @param column The allow-listed column name, "skin" or "aura".
     * @return The dialect-specific SQL.
     */
    protected abstract String upsertCosmeticSql(String column);

    // --- IMCIdentityCosmeticDB ---

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return runAsyncOrThrow(conn -> {
            for (String sql : schemaStatements()) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.executeUpdate();
                } catch (SQLException e) {
                    if (!isIgnorableSchemaError(e)) {
                        throw e;
                    }
                }
            }
        }, "Failed to initialize the cosmetic database schema");
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Cosmetics> getCosmetics(UUID identityUuid) {
        return supplyAsync(Cosmetics.NONE, conn -> {
            String sql = "SELECT skin, aura FROM identity_equipped_cosmetics WHERE identity_uuid = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, identityUuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Cosmetics(rs.getString("skin"), rs.getString("aura"));
                    }
                }
            }
            // No row is the normal state for a fresh identity, not an error.
            return Cosmetics.NONE;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveSkin(UUID identityUuid, String skin) {
        return saveColumn(identityUuid, "skin", skin);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveAura(UUID identityUuid, String aura) {
        return saveColumn(identityUuid, "aura", aura);
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        executor.shutdown();
    }

    // --- Internal helpers ---

    /**
     * Upserts one cosmetics column, leaving the other untouched.
     * @param identityUuid The identity UUID.
     * @param column The allow-listed column name.
     * @param value The new value, or null to clear.
     * @return A future that completes when saved.
     * @throws IllegalArgumentException If the column is not allow-listed.
     */
    private CompletableFuture<Void> saveColumn(UUID identityUuid, String column, String value) {
        if (!COLUMNS.contains(column)) {
            throw new IllegalArgumentException("Unsupported cosmetics column: " + column);
        }
        return runAsync(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(upsertCosmeticSql(column))) {
                ps.setString(1, identityUuid.toString());
                ps.setString(2, value);
                ps.executeUpdate();
            }
        });
    }

    /**
     * Runs a connection-scoped write asynchronously, logging any SQL failure
     * without failing the returned future.
     * @param action The action to run with an open connection.
     * @return A future that completes once the write finishes.
     */
    protected CompletableFuture<Void> runAsync(SqlConsumer action) {
        return CompletableFuture.runAsync(() -> {
            try (Connection conn = openConnection()) {
                action.accept(conn);
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Cosmetic database write failed", e);
            }
        }, executor);
    }

    /**
     * Runs a connection-scoped write asynchronously, wrapping any SQL failure
     * in an unchecked exception so the returned future completes exceptionally.
     * @param action The action to run with an open connection.
     * @param failureMessage The message for the wrapping exception.
     * @return A future that completes once the write finishes.
     */
    protected CompletableFuture<Void> runAsyncOrThrow(SqlConsumer action, String failureMessage) {
        return CompletableFuture.runAsync(() -> {
            try (Connection conn = openConnection()) {
                action.accept(conn);
            } catch (SQLException e) {
                throw new RuntimeException(failureMessage, e);
            }
        }, executor);
    }

    /**
     * Supplies a connection-scoped read asynchronously, returning a fallback on
     * failure so a briefly unreachable database renders the default appearance
     * rather than breaking the caller.
     * @param fallback The value to return if the read fails.
     * @param action The action that produces the result from an open connection.
     * @param <T> The result type.
     * @return A future that completes with the result, or the fallback on failure.
     */
    @SuppressWarnings("unchecked")
    protected <T> CompletableFuture<T> supplyAsync(Object fallback, SqlFunction<T> action) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = openConnection()) {
                return action.apply(conn);
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Cosmetic database read failed", e);
                return (T) fallback;
            }
        }, executor);
    }

    /**
     * A connection-scoped action that may throw a SQL failure.
     */
    @FunctionalInterface
    protected interface SqlConsumer {
        /**
         * Runs the action.
         * @param connection The open connection.
         * @throws SQLException If the statement fails.
         */
        void accept(Connection connection) throws SQLException;
    }

    /**
     * A connection-scoped action producing a result, which may throw a SQL failure.
     * @param <T> The result type.
     */
    @FunctionalInterface
    protected interface SqlFunction<T> {
        /**
         * Produces the result.
         * @param connection The open connection.
         * @return The result.
         * @throws SQLException If the statement fails.
         */
        T apply(Connection connection) throws SQLException;
    }
}
