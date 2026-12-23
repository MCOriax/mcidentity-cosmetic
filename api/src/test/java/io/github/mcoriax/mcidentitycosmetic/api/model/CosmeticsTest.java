package io.github.mcoriax.mcidentitycosmetic.api.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Cosmetics}.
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
    @DisplayName("A long skin blob is carried unchanged rather than truncated")
    void testLongSkinPreserved() {
        String blob = "a".repeat(4096);

        assertEquals(blob, new Cosmetics(blob, null).skin());
    }
}
