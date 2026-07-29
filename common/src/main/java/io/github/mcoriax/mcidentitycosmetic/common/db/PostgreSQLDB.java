package io.github.mcoriax.mcidentitycosmetic.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PostgreSQL implementation of the cosmetic persistence contract.
 *
 * <p>For networks that prefer PostgreSQL. The driver is downloaded at runtime
 * through the plugin.yml libraries section rather than shaded.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlCosmeticDB}.</p>
 */
public class PostgreSQLDB extends AbstractSqlCosmeticDB {

    /**
     * The JDBC connection URL.
     */
    private final String url;

    /**
     * The connection username.
     */
    private final String username;

    /**
     * The connection password.
     */
    private final String password;

    /**
     * @param host The server host.
     * @param port The server port.
     * @param database The database name.
     * @param username The connection username.
     * @param password The connection password.
     */
    public PostgreSQLDB(String host, int port, String database, String username, String password) {
        super(4, "MCIdentityCosmetic-PostgreSQL");
        this.url = "jdbc:postgresql://" + host + ":" + port + "/" + database;
        this.username = username;
        this.password = password;
        loadDriver("org.postgresql.Driver");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * PostgreSQL raises a duplicate-object error when a concurrent start has
     * already created the table; re-running the schema is meant to be harmless,
     * so that specific state is ignored.
     * @param e The schema failure.
     * @return True when the failure only means the object already exists.
     */
    @Override
    protected boolean isIgnorableSchemaError(SQLException e) {
        return "42P07".equals(e.getSQLState()) || "42710".equals(e.getSQLState());
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            "CREATE TABLE IF NOT EXISTS identity_equipped_cosmetics (identity_uuid VARCHAR(36) PRIMARY KEY, skin TEXT DEFAULT NULL, aura VARCHAR(255) DEFAULT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertCosmeticSql(String column) {
        return "INSERT INTO identity_equipped_cosmetics (identity_uuid, " + column + ") VALUES (?, ?) "
             + "ON CONFLICT (identity_uuid) DO UPDATE SET " + column + " = EXCLUDED." + column;
    }
}
