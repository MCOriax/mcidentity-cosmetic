package io.github.mcoriax.mcidentitycosmetic.common.db;

import java.util.Set;

/**
 * The names and statements of the one table this plugin owns, shared by every
 * backend so each is written once.
 */
final class CosmeticSchema {

    /**
     * The table (or Mongo collection) holding one row per identity.
     */
    static final String TABLE = "identity_equipped_cosmetics";

    /**
     * The skin column.
     */
    static final String SKIN = "skin";

    /**
     * The aura column.
     */
    static final String AURA = "aura";

    /**
     * The only column names ever interpolated into SQL.
     *
     * <p>A column name cannot be a bound parameter, so the upsert has to build
     * it into the statement. Restricting it to this frozen set is what keeps
     * that safe — nothing outside these two constants can ever reach the
     * statement text.</p>
     */
    static final Set<String> COLUMNS = Set.of(SKIN, AURA);

    /**
     * The table definition; its types are valid in SQLite, MySQL and PostgreSQL.
     */
    static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE
            + " (identity_uuid VARCHAR(36) PRIMARY KEY, skin TEXT DEFAULT NULL,"
            + " aura VARCHAR(255) DEFAULT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

    private CosmeticSchema() {
    }

    /**
     * The {@code ON CONFLICT} single-column upsert SQLite and PostgreSQL share,
     * with (identity_uuid, value) parameters.
     * @param column The allow-listed column name.
     * @return The SQL.
     */
    static String onConflictUpsert(String column) {
        return "INSERT INTO " + TABLE + " (identity_uuid, " + column + ") VALUES (?, ?) "
                + "ON CONFLICT (identity_uuid) DO UPDATE SET " + column + " = EXCLUDED." + column;
    }
}
