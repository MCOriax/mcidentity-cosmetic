package io.github.mcoriax.mcidentitycosmetic.common.db;

import java.sql.SQLException;

/**
 * PostgreSQL implementation of the cosmetic persistence contract.
 *
 * <p>For networks that prefer PostgreSQL. The driver is downloaded at runtime
 * through the plugin.yml libraries section rather than shaded. Only the
 * connection URL and the schema-error rule live here; every query is inherited
 * from {@link AbstractSqlCosmeticDB}.</p>
 */
public class PostgreSQLDB extends AbstractServerSqlCosmeticDB {

    /**
     * @param host The server host.
     * @param port The server port.
     * @param database The database name.
     * @param username The connection username.
     * @param password The connection password.
     */
    public PostgreSQLDB(String host, int port, String database, String username, String password) {
        super("MCIdentityCosmetic-PostgreSQL", "org.postgresql.Driver",
                "jdbc:postgresql://" + host + ":" + port + "/" + database, username, password);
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
}
