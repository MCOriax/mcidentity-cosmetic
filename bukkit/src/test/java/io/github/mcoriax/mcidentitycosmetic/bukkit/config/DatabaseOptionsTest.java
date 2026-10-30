package io.github.mcoriax.mcidentitycosmetic.bukkit.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Proves the connection settings are read from the section the type names.
 */
class DatabaseOptionsTest {

    @TempDir
    File dataFolder;

    @Test
    void sqliteFileResolvesAgainstTheDataFolder() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("database.sqlite.file", "custom.db");

        Map<String, Object> options = DatabaseOptions.read(config, "SQLite", dataFolder);

        assertEquals(new File(dataFolder, "custom.db").getAbsolutePath(), options.get("file"));
    }

    @Test
    void sqliteWithoutAFileUsesTheDefaultName() {
        Map<String, Object> options = DatabaseOptions.read(new YamlConfiguration(), "sqlite", dataFolder);

        assertEquals(new File(dataFolder, "mcidentitycosmetic.db").getAbsolutePath(), options.get("file"));
    }

    @Test
    void aliasesReadTheirCanonicalSection() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("database.postgresql.host", "pg.example");
        config.set("central_server.url", "https://central.example");

        assertEquals("pg.example", DatabaseOptions.read(config, "postgres", dataFolder).get("host"));
        assertEquals("https://central.example", DatabaseOptions.read(config, "central", dataFolder).get("url"));
    }
}
