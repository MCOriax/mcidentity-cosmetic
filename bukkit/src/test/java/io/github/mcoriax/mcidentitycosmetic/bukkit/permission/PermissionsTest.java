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
 * Proves the permission nodes the code checks are the ones
 * {@code plugin.yml} declares, and that the legacy node is still honoured.
 */
class PermissionsTest {

    /**
     * Every node a handler, the tab completer, or the menu checks.
     */
    private static final List<String> CHECKED = List.of(
            Permissions.USE, Permissions.INFO, Permissions.SKIN, Permissions.AURA, Permissions.VERSION);

    /**
     * Loads the {@code permissions} section of the distributed jar's descriptor.
     * @return The section.
     */
    private static ConfigurationSection permissions() {
        File file = new File("../platforms/engine/src/main/resources/plugin.yml");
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
        assertNotNull(section, "plugin.yml declares no permissions");
        return section;
    }

    @Test
    void everyCheckedNodeIsDeclaredWithItsDefault() {
        ConfigurationSection section = permissions();
        for (String node : CHECKED) {
            ConfigurationSection declared = section.getConfigurationSection(node);
            assertNotNull(declared, "plugin.yml does not declare " + node);
            assertFalse(declared.getString("description", "").isBlank(), node + " has no description");
        }
        assertEquals("true", section.getString(Permissions.USE + "/default"));
        assertEquals("true", section.getString(Permissions.INFO + "/default"));
        assertEquals("op", section.getString(Permissions.SKIN + "/default"));
        assertEquals("op", section.getString(Permissions.AURA + "/default"));
        assertEquals("op", section.getString(Permissions.VERSION + "/default"));
    }

    @Test
    void parentsListEveryChild() {
        ConfigurationSection section = permissions();
        Set<String> all = section.getConfigurationSection(Permissions.ALL + "/children").getKeys(false);
        assertTrue(all.containsAll(CHECKED), "the wildcard misses a node");
        assertTrue(all.contains(Permissions.ADMIN), "the wildcard misses admin");
        for (String parent : List.of(Permissions.ADMIN, Permissions.LEGACY_ADMIN)) {
            Set<String> children = section.getConfigurationSection(parent + "/children").getKeys(false);
            assertTrue(children.containsAll(Set.of(Permissions.SKIN, Permissions.AURA)), parent);
            assertEquals(parent.equals(Permissions.ADMIN), children.contains(Permissions.VERSION), parent);
            assertEquals("op", section.getString(parent + "/default"), parent);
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
