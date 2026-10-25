package io.github.mcoriax.mcidentitycosmetic.tools;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Who asked MCAgents to run a tool.
 *
 * <p>A platform-free copy of the two fields this plugin needs from MCAgents'
 * {@code AIAccount}: the account type and the account UUID. Everything else on
 * that record — the platform and the encrypted token — is none of this plugin's
 * business and is never read.</p>
 *
 * @param accountType The MCAgents caller type, for example {@code player} or
 *                    {@code server}; may be null when the caller is unknown.
 * @param accountUuid The caller's identifier within that type; may be null.
 */
public record ToolCaller(String accountType, String accountUuid) {

    /**
     * The MCAgents caller type of an in-game player.
     */
    public static final String PLAYER = "player";

    /**
     * Whether the caller claims to be a player.
     *
     * <p>This checks the account type only. A tool must still confirm that
     * {@link #playerUuid()} names a player who is online before trusting it.</p>
     *
     * @return True when the account type is {@value #PLAYER}, ignoring case.
     */
    public boolean isPlayer() {
        return accountType != null && PLAYER.equals(accountType.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * The caller's player UUID.
     *
     * @return The parsed UUID when the caller is a player with a well-formed
     *         account UUID, otherwise empty.
     */
    public Optional<UUID> playerUuid() {
        if (!isPlayer() || accountUuid == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(accountUuid.trim()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
