package io.github.mcoriax.mcidentitycosmetic.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * SQLite implementation of the cosmetic persistence contract.
 *
 * <p>The default backend: a zero-configuration local file, so a standalone server
 * works with no external database at all. The pool is fixed at one worker
 * because SQLite serialises writes and concurrent connections only contend.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlCosmeticDB}.</p>
 */
public class SQLiteDB extends AbstractSqlCosmeticDB {

    /**
     * The absolute path of the database file.
     */
    private final String file;

    /**
     * @param file The absolute path of the SQLite database file.
     */
    public SQLiteDB(String file) {
        super(1, "MCIdentityCosmetic-SQLite");
        this.file = file;
        loadDriver("org.sqlite.JDBC");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + file);
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            CosmeticSchema.CREATE_TABLE
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertCosmeticSql(String column) {
        return CosmeticSchema.onConflictUpsert(column);
    }
}
