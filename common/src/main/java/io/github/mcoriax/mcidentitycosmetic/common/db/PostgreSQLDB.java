package io.github.mcoriax.mcidentitycosmetic.common.db;

import io.github.mcengine.mclibs.common.MCLibsProvider;

import java.sql.SQLException;

/**
 * PostgreSQL implementation of the cosmetic persistence contract.
 *
 * <p>For networks that prefer PostgreSQL. MCLibs provides
 * the driver, so it is not shaded. Only the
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
     * @param verifyTls Whether to refuse a server without a valid certificate.
     */
    public PostgreSQLDB(String host, int port, String database, String username, String password,
                        boolean verifyTls) {
        super("MCIdentityCosmetic-PostgreSQL", "org.postgresql.Driver",
                MCLibsProvider.postgresqlUrl(host, port, database, verifyTls), username, password);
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
