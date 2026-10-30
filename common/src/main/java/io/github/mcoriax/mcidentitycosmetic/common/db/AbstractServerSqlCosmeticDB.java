package io.github.mcoriax.mcidentitycosmetic.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Base for the client-server SQL backends, which connect with a URL, a username
 * and a password. A client-server database handles concurrent connections, so
 * the pool is wider than SQLite's.
 */
public abstract class AbstractServerSqlCosmeticDB extends AbstractSqlCosmeticDB {

    /**
     * Worker threads for a client-server database.
     */
    private static final int POOL_SIZE = 4;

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
     * @param poolName The base name given to the worker threads.
     * @param driverClassName The JDBC driver class to register.
     * @param url The JDBC connection URL.
     * @param username The connection username.
     * @param password The connection password.
     */
    protected AbstractServerSqlCosmeticDB(String poolName, String driverClassName,
                                          String url, String username, String password) {
        super(POOL_SIZE, poolName);
        this.url = url;
        this.username = username;
        this.password = password;
        loadDriver(driverClassName);
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
