package io.github.mcoriax.mcidentitycosmetic.common;

import io.github.mcengine.mclibs.common.text.SkinTexture;

import java.util.regex.Pattern;

/** What may be stored as a skin and as an aura. */
public final class CosmeticValues {

    /** The only host the client loads a skin from. */
    private static final String SKIN_HOST = "textures.minecraft.net";

    private static final Pattern AURA = Pattern.compile("[A-Za-z0-9_.:-]{1,255}");

    private CosmeticValues() {
    }

    /**
     * Checks a skin.
     * @param skin The Base64 head texture, or null or blank for none.
     * @return The skin without surrounding spaces, or null for none.
     * @throws IllegalArgumentException When it is not a head texture of Mojang.
     */
    public static String skin(String skin) {
        if (skin == null || skin.isBlank()) {
            return null;
        }
        if (SkinTexture.skinUrl(skin).filter(url -> SKIN_HOST.equals(url.getHost())).isEmpty()) {
            throw new IllegalArgumentException("A skin is a Base64 head texture that names a skin on " + SKIN_HOST + ".");
        }
        return skin.strip();
    }

    /**
     * Checks an aura code.
     * @param aura The code, or null or blank for none.
     * @return The code without surrounding spaces, or null for none.
     * @throws IllegalArgumentException When it is too long or has other characters.
     */
    public static String aura(String aura) {
        if (aura == null || aura.isBlank()) {
            return null;
        }
        String code = aura.strip();
        if (!AURA.matcher(code).matches()) {
            throw new IllegalArgumentException(
                    "An aura code has at most 255 letters, digits and the characters _ . : and -.");
        }
        return code;
    }
}
