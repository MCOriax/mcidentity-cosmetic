package io.github.mcoriax.mcidentitycosmetic.common;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The whole API of MCIdentityCosmetic. Get it from Bukkit's services manager
 * under this class.
 *
 * <p>A player wears one skin and one aura, keyed by their player UUID. They stay
 * the same whichever profession the player wears. An aura is only a stored code:
 * MCIdentityCosmetic draws nothing for it.</p>
 *
 * <p>Every function may be called on any thread and none blocks. A future
 * completes on a storage thread, so go back to the player's thread before you use
 * the server API. When storage fails, a read gives {@link Cosmetics#NONE} and logs
 * a warning, and the future of a write fails. Two writes of one field for one player
 * may be stored in either order: wait for the first one.</p>
 *
 * <p>These functions check no permission and no worn profession, and fire no
 * event. Only the {@code /cosmetic} command does.</p>
 */
public class MCIdentityCosmeticProvider {

    private final IMCIdentityCosmeticDB database;
    private final AgentAccess agents;

    /**
     * Creates the provider over a storage backend. Only MCIdentityCosmetic does this.
     * @param database The storage backend.
     * @param agents The {@code agents} block of config.yml.
     */
    public MCIdentityCosmeticProvider(IMCIdentityCosmeticDB database, AgentAccess agents) {
        this.database = Objects.requireNonNull(database, "database");
        this.agents = Objects.requireNonNull(agents, "agents");
    }

    /**
     * Reads the skin and aura a player wears from storage, online or not.
     * @param playerUuid The player's UUID, not null.
     * @return A future with the cosmetics, {@link Cosmetics#NONE} when nothing is stored. Never a null value.
     * @throws NullPointerException When {@code playerUuid} is null.
     */
    public CompletableFuture<Cosmetics> getCosmetics(UUID playerUuid) {
        return database.getCosmetics(Objects.requireNonNull(playerUuid, "playerUuid"));
    }

    /**
     * Stores the skin of a player and leaves the aura as it is.
     * @param playerUuid The player's UUID, not null.
     * @param skin The Base64 head texture, or null or blank to clear it.
     * @return A future that completes once the value is stored. Fails when storage fails.
     * @throws NullPointerException When {@code playerUuid} is null.
     * @throws IllegalArgumentException When the value is not a valid one.
     */
    public CompletableFuture<Void> saveSkin(UUID playerUuid, String skin) {
        return database.saveSkin(Objects.requireNonNull(playerUuid, "playerUuid"), CosmeticValues.skin(skin));
    }

    /**
     * Stores the aura of a player and leaves the skin as it is.
     * @param playerUuid The player's UUID, not null.
     * @param aura The aura code, or null or blank to clear it. At most 255 letters, digits and
     *             the characters {@code _ . : -}.
     * @return A future that completes once the value is stored. Fails when storage fails.
     * @throws NullPointerException When {@code playerUuid} is null.
     * @throws IllegalArgumentException When the value is not a valid one.
     */
    public CompletableFuture<Void> saveAura(UUID playerUuid, String aura) {
        return database.saveAura(Objects.requireNonNull(playerUuid, "playerUuid"), CosmeticValues.aura(aura));
    }

    /**
     * Gets the {@code agents} block of config.yml as it is written.
     *
     * @return The settings; {@code global} values are not resolved.
     */
    public AgentsSettings getAgentsSettings() {
        return agents.settings();
    }

    /**
     * Gets the model the agent work of this plugin runs on: {@code agents.text}, or the one of
     * MCAgents when it is {@code global}.
     *
     * @return The model, blank when it is global and MCAgents has none.
     */
    public String getAgentsModel() {
        return agents.model(Modality.TEXT);
    }

    /**
     * Gets the OpenRouter API key the agent work of this plugin spends: {@code agents.token}, or the
     * one of MCAgents when it is {@code global}. Never log or show it.
     *
     * @return The key, blank when it is global and MCAgents has none.
     */
    public String getAgentsToken() {
        return agents.token();
    }
}
