package io.github.mcoriax.mcidentitycosmetic.common.db;

/**
 * MySQL implementation of the cosmetic persistence contract.
 *
 * <p>For networks with an existing MySQL or MariaDB deployment. Only the
 * connection URL and the upsert syntax live here; every query is inherited from
 * {@link AbstractSqlCosmeticDB}.</p>
 */
public class MySQLDB extends AbstractServerSqlCosmeticDB {

    /**
     * @param host The server host.
     * @param port The server port.
     * @param database The database name.
     * @param username The connection username.
     * @param password The connection password.
     */
    public MySQLDB(String host, int port, String database, String username, String password) {
        super("MCIdentityCosmetic-MySQL", "com.mysql.cj.jdbc.Driver",
                "jdbc:mysql://" + host + ":" + port + "/" + database
                        + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8",
                username, password);
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertCosmeticSql(String column) {
        return "INSERT INTO " + CosmeticSchema.TABLE + " (identity_uuid, " + column + ") VALUES (?, ?) "
             + "ON DUPLICATE KEY UPDATE " + column + " = VALUES(" + column + ")";
    }
}
