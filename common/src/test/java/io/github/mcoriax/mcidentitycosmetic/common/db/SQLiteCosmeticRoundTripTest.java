package io.github.mcoriax.mcidentitycosmetic.common.db;

import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Round trip tests for the SQLite backend against a real database file.
 *
 * <p>SQLite needs no external service, so the default backend is exercised for
 * real rather than over mocks. The other SQL dialects share every query with it
 * through the abstract base, so a bug in the shared logic shows up here.</p>
 */
class SQLiteCosmeticRoundTripTest {

    private static final UUID IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000d1");
    private static final UUID OTHER_IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000d2");

    private SQLiteDB database;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        database = new SQLiteDB(tempDir.resolve("cosmetics.db").toString());
        database.initializeSchema().join();
    }

    @Test
    @DisplayName("Re-running the schema is harmless")
    void testSchemaIdempotent() {
        assertDoesNotThrow(() -> database.initializeSchema().join());
    }

    @Test
    @DisplayName("A player with nothing set reads back as NONE, not missing")
    void testEmptyIdentity() {
        assertEquals(Cosmetics.NONE, database.getCosmetics(IDENTITY).join());
    }

    @Test
    @DisplayName("A saved skin reads back")
    void testSkinRoundTrip() {
        database.saveSkin(IDENTITY, "texture-blob").join();

        assertEquals("texture-blob", database.getCosmetics(IDENTITY).join().skin());
    }

    @Test
    @DisplayName("A saved aura reads back")
    void testAuraRoundTrip() {
        database.saveAura(IDENTITY, "ember").join();

        assertEquals("ember", database.getCosmetics(IDENTITY).join().aura());
    }

    @Test
    @DisplayName("Saving a skin never clears the aura")
    void testSkinSaveKeepsAura() {
        database.saveAura(IDENTITY, "ember").join();
        database.saveSkin(IDENTITY, "texture-blob").join();

        Cosmetics cosmetics = database.getCosmetics(IDENTITY).join();
        assertEquals("texture-blob", cosmetics.skin());
        assertEquals("ember", cosmetics.aura());
    }

    @Test
    @DisplayName("Saving an aura never clears the skin")
    void testAuraSaveKeepsSkin() {
        database.saveSkin(IDENTITY, "texture-blob").join();
        database.saveAura(IDENTITY, "ember").join();

        Cosmetics cosmetics = database.getCosmetics(IDENTITY).join();
        assertEquals("texture-blob", cosmetics.skin());
        assertEquals("ember", cosmetics.aura());
    }

    @Test
    @DisplayName("Clearing one field leaves the other in place")
    void testClearIsIsolated() {
        database.saveSkin(IDENTITY, "texture-blob").join();
        database.saveAura(IDENTITY, "ember").join();

        database.saveSkin(IDENTITY, null).join();

        Cosmetics cosmetics = database.getCosmetics(IDENTITY).join();
        assertFalse(cosmetics.hasSkin());
        assertEquals("ember", cosmetics.aura());
    }

    @Test
    @DisplayName("Saving over an existing value replaces it")
    void testOverwrite() {
        database.saveAura(IDENTITY, "ember").join();
        database.saveAura(IDENTITY, "frost").join();

        assertEquals("frost", database.getCosmetics(IDENTITY).join().aura());
    }

    @Test
    @DisplayName("Two players wear their cosmetics independently")
    void testIdentitiesIsolated() {
        database.saveAura(IDENTITY, "ember").join();
        database.saveAura(OTHER_IDENTITY, "frost").join();

        assertEquals("ember", database.getCosmetics(IDENTITY).join().aura());
        assertEquals("frost", database.getCosmetics(OTHER_IDENTITY).join().aura());
    }

    @Test
    @DisplayName("A long skin blob survives the round trip intact")
    void testLongSkinRoundTrip() {
        String blob = "a".repeat(8192);

        database.saveSkin(IDENTITY, blob).join();

        assertEquals(blob, database.getCosmetics(IDENTITY).join().skin());
    }

    @Test
    @DisplayName("A write that failed is not reported as done")
    void testFailedWriteReachesTheCaller(@TempDir Path tempDir) {
        SQLiteDB unreachable = new SQLiteDB(tempDir.resolve("missing/cosmetics.db").toString());

        assertThrows(CompletionException.class, () -> unreachable.saveSkin(IDENTITY, "texture-blob").join());
        assertThrows(CompletionException.class, () -> unreachable.saveAura(IDENTITY, null).join());
    }

    @Test
    @DisplayName("Shutdown waits for the writes already queued")
    void testShutdownKeepsQueuedWrites() throws SQLException {
        for (int i = 0; i < 200; i++) {
            database.saveSkin(new UUID(0, i), "skin-" + i);
        }

        database.shutdown();

        try (Connection connection = database.openConnection();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM identity_equipped_cosmetics")) {
            rows.next();
            assertEquals(200, rows.getInt(1));
        }
    }
}
