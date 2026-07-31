package io.github.mcoriax.mcidentitycosmetic.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * MySQL implementation of the cosmetic persistence contract.
 *
 * <p>For networks with an existing MySQL or MariaDB deployment. A client-server
 * database handles concurrent connections, so the pool is wider than SQLite's.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlCosmeticDB}.</p>
 */
public class MySQLDB extends AbstractSqlCosmeticDB {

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
    public MySQLDB(String host, int port, String database, String username, String password) {
        super(4, "MCIdentityCosmetic-MySQL");
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + database
                 + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8";
        this.username = username;
        this.password = password;
        loadDriver("com.mysql.cj.jdbc.Driver");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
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
             + "ON DUPLICATE KEY UPDATE " + column + " = VALUES(" + column + ")";
    }
}
