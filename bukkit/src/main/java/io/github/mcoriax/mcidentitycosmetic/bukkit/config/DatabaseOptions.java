package io.github.mcoriax.mcidentitycosmetic.bukkit.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Reads the connection settings of the configured storage backend from
 * {@code config.yml}.
 */
public final class DatabaseOptions {

    /**
     * The SQLite file name used when {@code database.sqlite.file} is not set.
     */
    private static final String DEFAULT_SQLITE_FILE = "mcidentitycosmetic.db";

    private DatabaseOptions() {
    }

    /**
     * Collects the connection settings of the selected database type.
     * @param config The plugin configuration.
     * @param type The configured database type.
     * @param dataFolder The plugin data folder, against which the SQLite file
     *                   name is resolved; created when SQLite is selected.
     * @return The connection settings passed to the backend factory.
     */
    public static Map<String, Object> read(FileConfiguration config, String type, File dataFolder) {
        String normalized = type == null ? "" : type.trim().toLowerCase(Locale.ROOT);

        ConfigurationSection section = config.getConfigurationSection(sectionPath(normalized));
        Map<String, Object> options = section != null
                ? new HashMap<>(section.getValues(false)) : new HashMap<>();

        if (normalized.equals("sqlite") || normalized.isEmpty()) {
            // The configured file name is relative to the plugin data folder.
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }
            String fileName = options.getOrDefault("file", DEFAULT_SQLITE_FILE).toString();
            options.put("file", new File(dataFolder, fileName).getAbsolutePath());
        }
        return options;
    }

    /**
     * Maps a database type, aliases included, to its {@code config.yml} section.
     * @param normalized The trimmed, lower-cased type.
     * @return The section path.
     */
    private static String sectionPath(String normalized) {
        return switch (normalized) {
            case "central", "central_server" -> "central_server";
            case "postgres" -> "database.postgresql";
            case "mongo" -> "database.mongodb";
            case "mariadb" -> "database.mysql";
            default -> "database." + normalized;
        };
    }
}
