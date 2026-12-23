package io.github.mcoriax.mcidentitycosmetic.api.model;

/**
 * The appearance equipped on a player: a skin and an aura.
 *
 * <p>Both fields are independent and both are optional. A player with neither
 * set renders the default for its profession, so absent means "use the default",
 * never "invalid".</p>
 *
 * @param skin The Base64 profile-property head texture, or null when none is
 *             set. Opaque to this plugin: it is owned by the client and Mojang's
 *             session service, carried here and never parsed.
 * @param aura The aura system code, or null when none is set.
 */
public record Cosmetics(String skin, String aura) {

    /**
     * A player wearing neither a skin nor an aura.
     */
    public static final Cosmetics NONE = new Cosmetics(null, null);

    /**
     * Normalises the stored values, dropping blanks so an empty string and an
     * absent value mean the same thing.
     */
    public Cosmetics {
        skin = blankToNull(skin);
        aura = blankToNull(aura);
    }

    /**
     * Whether a skin is set.
     * @return True when this player wears a skin.
     */
    public boolean hasSkin() {
        return skin != null;
    }

    /**
     * Whether an aura is set.
     * @return True when this player wears an aura.
     */
    public boolean hasAura() {
        return aura != null;
    }

    /**
     * Trims a value and maps blanks to null.
     * @param value The raw value.
     * @return The trimmed value, or null when absent or blank.
     */
    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
