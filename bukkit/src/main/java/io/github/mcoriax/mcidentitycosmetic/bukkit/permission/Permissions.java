package io.github.mcoriax.mcidentitycosmetic.bukkit.permission;

import org.bukkit.permissions.Permissible;

import java.util.Set;

/**
 * Every permission node MCIdentityCosmetic declares, in one place.
 *
 * <p>The nodes are namespaced under {@code mcoriax.mcidentity.cosmetic} so all of the
 * MCIdentity plugins sit under one prefix a server owner can grant or revoke as
 * a group. Each subcommand has its own node, an {@code .admin} parent grants
 * every administrative child at once, and {@code .*} grants everything.</p>
 *
 * <p>Player-facing nodes default to {@code true} in {@code plugin.yml}, so a
 * server that never touches permissions behaves exactly as it did before these
 * nodes existed. Administrative nodes default to operators only.</p>
 *
 * <p>Declared here rather than as string literals at each call site: a typo in a
 * literal fails open or closed silently, whereas a typo in a constant does not
 * compile.</p>
 */
public final class Permissions {

    /**
     * The prefix every node in this plugin shares.
     */
    public static final String ROOT = "mcoriax.mcidentity.cosmetic";

    /**
     * Grants every administrative command in this plugin.
     */
    public static final String ADMIN = ROOT + ".admin";

    /**
     * Grants every command in this plugin, player and administrative alike.
     */
    public static final String ALL = ROOT + ".*";

    /**
     * Permission for {@code command.use}. Granted to every player by default.
     */
    public static final String USE = ROOT + ".command.use";

    /**
     * Permission for {@code command.info}. Granted to every player by default.
     */
    public static final String INFO = ROOT + ".command.info";

    /**
     * Permission for {@code command.skin}. Operators only by default.
     */
    public static final String SKIN = ROOT + ".command.skin";

    /**
     * Permission for {@code command.aura}. Operators only by default.
     */
    public static final String AURA = ROOT + ".command.aura";

    /**
     * Check for a newer version.
     */
    public static final String VERSION = ROOT + ".command.version";

    /**
     * The administrative node this plugin checked before the namespaced nodes
     * existed. Still accepted for {@link #SKIN} and {@link #AURA}, and declared in
     * {@code plugin.yml} with both as children, so a server that granted it keeps
     * working.
     */
    public static final String LEGACY_ADMIN = "mcidentitycosmetic.admin";

    /**
     * The nodes the legacy administrative node still grants.
     */
    /** Showing what another player wears. Operators only by default. */
    public static final String INFO_OTHERS = ROOT + ".command.info.others";

    /** Setting or clearing the skin of another player. Operators only by default. */
    public static final String SKIN_OTHERS = ROOT + ".command.skin.others";

    /** Setting or clearing the aura of another player. Operators only by default. */
    public static final String AURA_OTHERS = ROOT + ".command.aura.others";

    private static final Set<String> LEGACY_ADMIN_CHILDREN = Set.of(SKIN, AURA);

    private Permissions() {
    }

    /**
     * Whether a sender holds a node, honouring {@link #LEGACY_ADMIN} for the
     * administrative nodes it used to cover.
     *
     * @param permissible The sender to check.
     * @param node        One of the nodes declared in this class.
     * @return True when the sender may use what the node guards.
     */
    public static boolean has(Permissible permissible, String node) {
        if (permissible.hasPermission(node)) {
            return true;
        }
        return LEGACY_ADMIN_CHILDREN.contains(node) && permissible.hasPermission(LEGACY_ADMIN);
    }
}
