package io.github.mcoriax.mcidentitycosmetic.common;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CosmeticValuesTest {

    private static String texture(String url) {
        return Base64.getEncoder().encodeToString(
                ("{\"textures\":{\"SKIN\":{\"url\":\"" + url + "\"}}}").getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void onlyAMojangTextureIsASkin() {
        String skin = texture("http://textures.minecraft.net/texture/abc");
        assertEquals(skin, CosmeticValues.skin(" " + skin + " "));
        assertNull(CosmeticValues.skin(" "));
        assertThrows(IllegalArgumentException.class, () -> CosmeticValues.skin("hello"));
        assertThrows(IllegalArgumentException.class, () -> CosmeticValues.skin(texture("http://example.com/abc")));
        assertThrows(IllegalArgumentException.class,
                () -> CosmeticValues.skin(texture("http://textures.minecraft.net.example.com/abc")));
    }

    @Test
    void anAuraIsAShortCode() {
        assertEquals("my:ember-2", CosmeticValues.aura(" my:ember-2 "));
        assertNull(CosmeticValues.aura(null));
        assertThrows(IllegalArgumentException.class, () -> CosmeticValues.aura("a b"));
        assertThrows(IllegalArgumentException.class, () -> CosmeticValues.aura("a".repeat(256)));
    }
}
