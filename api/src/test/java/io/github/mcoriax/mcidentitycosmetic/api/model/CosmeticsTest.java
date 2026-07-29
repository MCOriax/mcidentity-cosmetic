package io.github.mcoriax.mcidentitycosmetic.api.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Cosmetics}.
 *
 * <p>The independence of the two fields is the property most worth protecting:
 * changing one must never clear the other.</p>
 */
class CosmeticsTest {

    @Test
    @DisplayName("Values are trimmed and blanks become absent")
    void testNormalization() {
        Cosmetics cosmetics = new Cosmetics("  texture  ", "   ");

        assertEquals("texture", cosmetics.skin());
        assertNull(cosmetics.aura());
    }

    @Test
    @DisplayName("An empty string and an absent value mean the same thing")
    void testBlankIsAbsent() {
        assertFalse(new Cosmetics("", null).hasSkin());
        assertFalse(new Cosmetics(null, "").hasAura());
        assertEquals(Cosmetics.NONE, new Cosmetics("  ", "  "));
    }

    @Test
    @DisplayName("NONE wears neither a skin nor an aura")
    void testNone() {
        assertFalse(Cosmetics.NONE.hasSkin());
        assertFalse(Cosmetics.NONE.hasAura());
    }

    @Test
    @DisplayName("Changing the skin leaves the aura untouched")
    void testWithSkinKeepsAura() {
        Cosmetics original = new Cosmetics("old-skin", "ember");

        Cosmetics updated = original.withSkin("new-skin");

        assertEquals("new-skin", updated.skin());
        assertEquals("ember", updated.aura());
    }

    @Test
    @DisplayName("Changing the aura leaves the skin untouched")
    void testWithAuraKeepsSkin() {
        Cosmetics original = new Cosmetics("texture", "old-aura");

        Cosmetics updated = original.withAura("new-aura");

        assertEquals("texture", updated.skin());
        assertEquals("new-aura", updated.aura());
    }

    @Test
    @DisplayName("Clearing one field leaves the other in place")
    void testClearingIsIsolated() {
        Cosmetics original = new Cosmetics("texture", "ember");

        assertEquals("ember", original.withSkin(null).aura());
        assertEquals("texture", original.withAura(null).skin());
    }

    @Test
    @DisplayName("A long skin blob is carried unchanged rather than truncated")
    void testLongSkinPreserved() {
        String blob = "a".repeat(4096);

        assertEquals(blob, new Cosmetics(blob, null).skin());
    }
}
