package io.github.mcoriax.mcidentitycosmetic.api.model;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * The profession a player is currently wearing, as this plugin needs it.
 *
 * <p>Carries which player owns the skin and aura, and which profession they
 * wear. Since MCIdentity 5.0.0 a
 * player has one character, keyed by their own UUID, and wears one profession
 * at a time.</p>
 *
 * @param playerUuid     The player's own UUID, which keys their cosmetics.
 * @param professionCode The worn profession code, normalised to lower case.
 */
public record ActiveProfession(UUID playerUuid, String professionCode) {

    /**
     * The reserved code of the built-in base profession.
     */
    public static final String BASE_PROFESSION = "player";

    /**
     * Normalises the profession code so comparisons never depend on casing or
     * stray whitespace typed into a config file.
     *
     * @param playerUuid     The player's UUID.
     * @param professionCode The profession code.
     */
    public ActiveProfession {
        Objects.requireNonNull(playerUuid, "playerUuid");
        professionCode = professionCode == null
                ? null
                : professionCode.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Whether this is the built-in base profession.
     *
     * <p>Informational only: this plugin does not gate cosmetics on it, because
     * the base profession has always been allowed to wear skins and auras.</p>
     *
     * @return True when the player wears the reserved base profession.
     */
    public boolean isBaseProfession() {
        return BASE_PROFESSION.equals(professionCode);
    }
}
