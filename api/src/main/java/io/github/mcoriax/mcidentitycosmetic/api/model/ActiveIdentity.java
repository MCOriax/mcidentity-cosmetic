package io.github.mcoriax.mcidentitycosmetic.api.model;

import java.util.Locale;
import java.util.UUID;

/**
 * The identity a player is currently wearing.
 *
 * <p>Read from the core MCIdentity plugin and carried through this plugin as an
 * opaque pair: the UUID every row is keyed by, and the profession code. Nothing
 * else about the identity is this plugin's business.</p>
 *
 * <p>Unlike runes, cosmetics are <strong>not</strong> restricted by profession.
 * The core plugin's long-standing rule is that the base "player" profession may
 * wear skins and auras but may not equip runes, so this plugin lets every
 * identity change its appearance. {@link #isBaseProfession()} is exposed for
 * integrating plugins that want their own rule, not because this one applies
 * any.</p>
 *
 * @param identityUuid   The UUID of the identity, and the key for every row this
 *                       plugin stores.
 * @param professionCode The profession system code of that identity, lower-cased.
 */
public record ActiveIdentity(UUID identityUuid, String professionCode) {

    /**
     * The permanent built-in profession reserved for a player's primary
     * identity.
     */
    public static final String BASE_PROFESSION = "player";

    /**
     * Normalises the profession code so comparisons are case-insensitive.
     * @throws NullPointerException if the identity UUID is null.
     */
    public ActiveIdentity {
        if (identityUuid == null) {
            throw new NullPointerException("identityUuid");
        }
        professionCode = professionCode == null
                ? null : professionCode.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Whether this identity is the base "player" profession.
     *
     * <p>Informational only: this plugin does not gate cosmetics on it, because
     * the base profession has always been allowed to wear skins and auras.</p>
     * @return True when the identity is the base profession.
     */
    public boolean isBaseProfession() {
        return BASE_PROFESSION.equals(professionCode);
    }
}
