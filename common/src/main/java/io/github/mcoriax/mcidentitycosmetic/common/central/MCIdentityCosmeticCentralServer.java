package io.github.mcoriax.mcidentitycosmetic.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mcoriax.mcidentity.common.central.CentralStorageClient;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Central server implementation of the cosmetic persistence contract.
 *
 * <p>Instead of opening a database connection, every operation is a JSON call to
 * the MCIdentity central REST server, which owns cosmetic data for the whole
 * network. A single pooled {@link CentralStorageClient} with keep-alive connections is
 * reused for all requests, and every call stays fully asynchronous, so the game
 * thread is never blocked.</p>
 *
 * <p>The API applies a partial update: only the field present in the body
 * changes, which is what keeps saving a skin from clearing an aura.</p>
 */
public class MCIdentityCosmeticCentralServer implements IMCIdentityCosmeticDB {

    /**
     * Path prefix of the player resource on the central server.
     */
    private static final String IDENTITY_PATH = "/v1/identities/";

    /**
     * Path segment of a player's cosmetics sub-resource.
     */
    private static final String COSMETICS_PATH = "/cosmetics";

    /**
     * Transport shared with the core plugin and the other add-ons.
     */
    private final CentralStorageClient http;

    /**
     * Creates a client for the given central server.
     * @param baseUrl The base URL of the central server, e.g. {@code https://server.com}.
     * @param token An issued {@code mcc_} key, or the master key.
     * @param timeoutSeconds The connect and request timeout in seconds.
     */
    public MCIdentityCosmeticCentralServer(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralStorageClient(baseUrl, token, timeoutSeconds);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return http.checkHealth();
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Cosmetics> getCosmetics(UUID playerUuid) {
        return http.read(cosmeticsPath(playerUuid), Cosmetics.NONE, json -> {
            JsonObject o = json.getAsJsonObject();
            return new Cosmetics(asStringOrNull(o.get("skin")), asStringOrNull(o.get("aura")));
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveSkin(UUID playerUuid, String skin) {
        JsonObject body = new JsonObject();
        body.addProperty("skin", skin);
        return save(playerUuid, body);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveAura(UUID playerUuid, String aura) {
        JsonObject body = new JsonObject();
        body.addProperty("aura", aura);
        return save(playerUuid, body);
    }

    /** Waits for the running requests, then closes the connections. */
    @Override
    public void shutdown() {
        http.close();
    }

    // --- Internal helpers ---

    /**
     * Sends a change and fails when the server did not make it.
     * @param playerUuid The player's UUID.
     * @param body The field that changes.
     * @return A future that completes when saved.
     */
    private CompletableFuture<Void> save(UUID playerUuid, JsonObject body) {
        return http.send("PUT", cosmeticsPath(playerUuid), body).thenAccept(response -> {
            if (response.statusCode() / 100 != 2) {
                throw new IllegalStateException("The central server answered HTTP " + response.statusCode());
            }
        });
    }

    /**
     * Builds the path of a player's cosmetics resource.
     * @param playerUuid The player the path addresses.
     * @return The request path, relative to the base URI.
     */
    private static String cosmeticsPath(UUID playerUuid) {
        return IDENTITY_PATH + playerUuid + COSMETICS_PATH;
    }

    /**
     * Extracts a string from a JSON member, mapping JSON null to Java null.
     * @param element The JSON member, possibly null or JSON null.
     * @return The string value, or null.
     */
    private static String asStringOrNull(JsonElement element) {
        return element == null || element.isJsonNull() ? null : element.getAsString();
    }
}
