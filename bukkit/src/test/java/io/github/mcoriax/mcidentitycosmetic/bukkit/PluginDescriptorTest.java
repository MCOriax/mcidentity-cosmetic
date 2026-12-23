package io.github.mcoriax.mcidentitycosmetic.bukkit;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Proves the {@code plugin.yml} and {@code config.yml} of the distributed jar fit the plugin class.
 */
class PluginDescriptorTest {

    private static YamlConfiguration resource(String name) {
        return YamlConfiguration.loadConfiguration(new File("../platforms/engine/src/main/resources", name));
    }

    @Test
    void descriptorNamesThePluginItsCommandAndItsRequiredPlugins() {
        YamlConfiguration descriptor = resource("plugin.yml");

        assertEquals(MCIdentityCosmeticPlugin.class.getName(), descriptor.getString("main"));
        assertNotNull(descriptor.getConfigurationSection("commands.cosmetic"));
        assertEquals(List.of("MCLibs", "MCIdentity"), descriptor.getStringList("depend"));
    }

    @Test
    void thePluginShipsDisabled() {
        assertEquals(Boolean.FALSE, resource("config.yml").get("enable"));
    }
}
