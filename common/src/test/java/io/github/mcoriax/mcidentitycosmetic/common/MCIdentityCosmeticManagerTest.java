package io.github.mcoriax.mcidentitycosmetic.common;

import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.common.central.MCIdentityCosmeticCentralServer;
import io.github.mcoriax.mcidentitycosmetic.common.db.MySQLDB;
import io.github.mcoriax.mcidentitycosmetic.common.db.PostgreSQLDB;
import io.github.mcoriax.mcidentitycosmetic.common.db.SQLiteDB;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the backend factory, which turns {@code database.type} into a
 * concrete storage implementation.
 */
class MCIdentityCosmeticManagerTest {

    @Test
    @DisplayName("Each supported type creates its own backend")
    void testSupportedTypes(@TempDir Path tempDir) {
        String file = tempDir.resolve("cosmetics.db").toString();

        assertInstanceOf(SQLiteDB.class,
                MCIdentityCosmeticManager.createDatabase("sqlite", Map.of("file", file)));
        assertInstanceOf(MySQLDB.class,
                MCIdentityCosmeticManager.createDatabase("mysql", Map.of()));
        assertInstanceOf(PostgreSQLDB.class,
                MCIdentityCosmeticManager.createDatabase("postgresql", Map.of()));
        assertInstanceOf(MCIdentityCosmeticCentralServer.class,
                MCIdentityCosmeticManager.createDatabase("central", Map.of("url", "https://example.test")));
    }

    @Test
    @DisplayName("Aliases resolve to the same backend as their canonical name")
    void testAliases() {
        assertInstanceOf(MySQLDB.class,
                MCIdentityCosmeticManager.createDatabase("mariadb", Map.of()));
        assertInstanceOf(PostgreSQLDB.class,
                MCIdentityCosmeticManager.createDatabase("postgres", Map.of()));
        assertInstanceOf(MCIdentityCosmeticCentralServer.class,
                MCIdentityCosmeticManager.createDatabase("central_server", Map.of("url", "https://example.test")));
    }

    @Test
    @DisplayName("The type is matched case-insensitively and ignoring whitespace")
    void testTypeNormalized(@TempDir Path tempDir) {
        String file = tempDir.resolve("cosmetics.db").toString();
        assertInstanceOf(SQLiteDB.class,
                MCIdentityCosmeticManager.createDatabase("  SQLite ", Map.of("file", file)));
    }

    @Test
    @DisplayName("An absent type falls back to the zero-configuration SQLite default")
    void testDefaultsToSqlite(@TempDir Path tempDir) {
        IMCIdentityCosmeticDB database = MCIdentityCosmeticManager.createDatabase(
                null, Map.of("file", tempDir.resolve("cosmetics.db").toString()));
        assertInstanceOf(SQLiteDB.class, database);
    }

    @Test
    @DisplayName("An unknown type is rejected rather than silently defaulted")
    void testUnknownTypeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> MCIdentityCosmeticManager.createDatabase("cassandra", Map.of()));
    }

    @Test
    @DisplayName("Absent connection settings fall back instead of throwing")
    void testMissingOptionsFallBack() {
        assertDoesNotThrow(() -> MCIdentityCosmeticManager.createDatabase("mysql", Map.of()));
        assertDoesNotThrow(() -> MCIdentityCosmeticManager.createDatabase("mysql", null));
    }

    @Test
    @DisplayName("A port given as text is parsed, and nonsense falls back")
    void testPortParsing() {
        assertDoesNotThrow(() ->
                MCIdentityCosmeticManager.createDatabase("mysql", Map.of("port", "3307")));
        assertDoesNotThrow(() ->
                MCIdentityCosmeticManager.createDatabase("mysql", Map.of("port", "not-a-number")));
    }
}
