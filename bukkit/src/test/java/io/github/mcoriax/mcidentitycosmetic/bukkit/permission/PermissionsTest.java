package io.github.mcoriax.mcidentitycosmetic.bukkit.permission;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.permissions.Permissible;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Proves the permission nodes the code checks are the ones every
 * {@code plugin.yml} declares, and that the legacy node is still honoured.
 */
class PermissionsTest {

    /**
     * The four platform descriptors, relative to the {@code bukkit} module.
     */
    private static final List<String> DESCRIPTORS = List.of("engine", "spigotmc", "papermc", "foliamc");

    /**
     * Every node a handler, the tab completer, or the menu checks.
     */
    private static final List<String> CHECKED = List.of(
            Permissions.USE, Permissions.INFO, Permissions.SKIN, Permissions.AURA);

    /**
     * Loads one platform's {@code permissions} section.
     * @param platform The platform module name.
     * @return The section.
     */
    private static ConfigurationSection permissions(String platform) {
        File file = new File("../platforms/" + platform + "/src/main/resources/plugin.yml");
        assertTrue(file.isFile(), "missing " + file);
        // Node names contain dots, so paths are separated by '/' instead.
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().pathSeparator('/');
        try {
            yaml.load(file);
        } catch (IOException | InvalidConfigurationException e) {
            throw new AssertionError("unreadable " + file, e);
        }
        ConfigurationSection section = yaml.getConfigurationSection("permissions");
        assertNotNull(section, platform + " declares no permissions");
        return section;
    }

    @Test
    void everyCheckedNodeIsDeclaredWithItsDefaultOnEveryPlatform() {
        for (String platform : DESCRIPTORS) {
            ConfigurationSection section = permissions(platform);
            for (String node : CHECKED) {
                ConfigurationSection declared = section.getConfigurationSection(node);
                assertNotNull(declared, platform + " does not declare " + node);
                assertFalse(declared.getString("description", "").isBlank(), node + " has no description");
            }
            assertEquals("true", section.getString(Permissions.USE + "/default"), platform);
            assertEquals("true", section.getString(Permissions.INFO + "/default"), platform);
            assertEquals("op", section.getString(Permissions.SKIN + "/default"), platform);
            assertEquals("op", section.getString(Permissions.AURA + "/default"), platform);
        }
    }

    @Test
    void parentsListEveryChildOnEveryPlatform() {
        for (String platform : DESCRIPTORS) {
            ConfigurationSection section = permissions(platform);
            Set<String> all = section.getConfigurationSection(Permissions.ALL + "/children").getKeys(false);
            assertTrue(all.containsAll(CHECKED), platform + " wildcard misses a node");
            assertTrue(all.contains(Permissions.ADMIN), platform + " wildcard misses admin");
            for (String parent : List.of(Permissions.ADMIN, Permissions.LEGACY_ADMIN)) {
                Set<String> children = section.getConfigurationSection(parent + "/children").getKeys(false);
                assertEquals(Set.of(Permissions.SKIN, Permissions.AURA), children, platform + " " + parent);
                assertEquals("op", section.getString(parent + "/default"), platform + " " + parent);
            }
        }
    }

    @Test
    void legacyAdminStillGrantsSkinAndAuraOnly() {
        Permissible legacy = mock(Permissible.class);
        when(legacy.hasPermission(Permissions.LEGACY_ADMIN)).thenReturn(true);

        assertTrue(Permissions.has(legacy, Permissions.SKIN));
        assertTrue(Permissions.has(legacy, Permissions.AURA));
        assertFalse(Permissions.has(legacy, Permissions.INFO));
    }

    @Test
    void aSenderWithoutTheNodeIsRefused() {
        Permissible player = mock(Permissible.class);
        when(player.hasPermission(Permissions.INFO)).thenReturn(true);

        assertTrue(Permissions.has(player, Permissions.INFO));
        assertFalse(Permissions.has(player, Permissions.SKIN));
        assertFalse(Permissions.has(player, Permissions.AURA));
    }
}
