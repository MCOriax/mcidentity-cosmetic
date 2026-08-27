package io.github.mcoriax.mcidentitycosmetic.common.central;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Central server implementation of the cosmetic persistence contract.
 *
 * <p>Instead of opening a database connection, every operation is a JSON call to
 * the MCIdentity central REST server, which owns cosmetic data for the whole
 * network. A single pooled {@link HttpClient} with keep-alive connections is
 * reused for all requests, and every call stays fully asynchronous, so the game
 * thread is never blocked.</p>
 *
 * <p>The API applies a partial update: only the field present in the body
 * changes, which is what keeps saving a skin from clearing an aura.</p>
 */
public class MCIdentityCosmeticCentralServer implements IMCIdentityCosmeticDB {

    /**
     * Logger for transport and protocol failures.
     */
    private static final Logger LOGGER =
            Logger.getLogger(MCIdentityCosmeticCentralServer.class.getName());

    /**
     * JSON codec configured to keep explicit nulls, which the API uses to clear
     * a field.
     */
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    /**
     * Path prefix of the identity resource on the central server.
     */
    private static final String IDENTITY_PATH = "/v1/identities/";

    /**
     * Path segment of an identity's cosmetics sub-resource.
     */
    private static final String COSMETICS_PATH = "/cosmetics";

    /**
     * Shared HTTP client holding the connection pool for all requests.
     */
    private final HttpClient client;

    /**
     * Base URI of the central server, without a trailing slash.
     */
    private final URI baseUri;

    /**
     * Value of the Authorization header sent with every request.
     */
    private final String authHeader;

    /**
     * Per-request timeout.
     */
    private final Duration timeout;

    /**
     * Creates a client for the given central server.
     * @param baseUrl The base URL of the central server, e.g. {@code https://server.com}.
     * @param token The bearer token matching the server's read-write credential.
     * @param timeoutSeconds The connect and request timeout in seconds.
     */
    public MCIdentityCosmeticCentralServer(String baseUrl, String token, int timeoutSeconds) {
        this.baseUri = URI.create(baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl);
        this.authHeader = "Bearer " + token;
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        // Redirects are never followed so the bearer token can only ever be
        // sent to the configured host.
        this.client = HttpClient.newBuilder()
                .connectTimeout(this.timeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(baseUri.getPath() + "/health"))
                .timeout(timeout)
                .GET()
                .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException(
                                "Central server health check failed with status " + response.statusCode());
                    }
                });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Cosmetics> getCosmetics(UUID identityUuid) {
        return read(cosmeticsPath(identityUuid), Cosmetics.NONE, json -> {
            JsonObject o = json.getAsJsonObject();
            return new Cosmetics(asStringOrNull(o.get("skin")), asStringOrNull(o.get("aura")));
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveSkin(UUID identityUuid, String skin) {
        JsonObject body = new JsonObject();
        body.addProperty("skin", skin);
        return write("PUT", cosmeticsPath(identityUuid), body);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> saveAura(UUID identityUuid, String aura) {
        JsonObject body = new JsonObject();
        body.addProperty("aura", aura);
        return write("PUT", cosmeticsPath(identityUuid), body);
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        // The HttpClient owns only daemon threads and needs no explicit close.
    }

    // --- Internal helpers ---

    /**
     * Builds the path of an identity's cosmetics resource.
     * @param identityUuid The identity the path addresses.
     * @return The request path, relative to the base URI.
     */
    private static String cosmeticsPath(UUID identityUuid) {
        return IDENTITY_PATH + identityUuid + COSMETICS_PATH;
    }

    /**
     * Extracts a string from a JSON member, mapping JSON null to Java null.
     * @param element The JSON member, possibly null or JSON null.
     * @return The string value, or null.
     */
    private static String asStringOrNull(JsonElement element) {
        return element == null || element.isJsonNull() ? null : element.getAsString();
    }

    /**
     * Builds and sends a request.
     * @param method The HTTP method.
     * @param path The API path.
     * @param body The JSON body, or null for a bodyless request.
     * @return A future with the raw HTTP response.
     */
    private CompletableFuture<HttpResponse<String>> send(String method, String path, JsonObject body) {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(GSON.toJson(body));
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(baseUri.getPath() + path))
                .timeout(timeout)
                .header("Authorization", authHeader)
                .header("Content-Type", "application/json")
                .method(method, publisher)
                .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Runs a write call, logging any transport or protocol failure without
     * failing the returned future.
     * @param method The HTTP method.
     * @param path The API path.
     * @param body The JSON body.
     * @return A future that completes when the write finishes.
     */
    private CompletableFuture<Void> write(String method, String path, JsonObject body) {
        return send(method, path, body)
                .thenAccept(response -> {
                    if (response.statusCode() / 100 != 2) {
                        LOGGER.warning(() -> method + " " + path
                                + " failed with status " + response.statusCode());
                    }
                })
                .exceptionally(ex -> {
                    LOGGER.log(Level.WARNING, ex, () -> method + " " + path + " failed");
                    return null;
                });
    }

    /**
     * Runs a read call and parses the JSON payload, resolving to the given
     * fallback on 404, any other non-2xx status, or a transport failure.
     * @param path The API path.
     * @param fallback The neutral value used when the read fails.
     * @param parser Converts the response JSON into the result.
     * @param <T> The result type.
     * @return A future with the parsed result or the fallback.
     */
    @SuppressWarnings("unchecked")
    private <T> CompletableFuture<T> read(String path, Object fallback, Function<JsonElement, T> parser) {
        return send("GET", path, null)
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        return parser.apply(JsonParser.parseString(response.body()));
                    }
                    if (response.statusCode() != 404) {
                        LOGGER.warning(() -> "GET " + path
                                + " failed with status " + response.statusCode());
                    }
                    return (T) fallback;
                })
                .exceptionally(ex -> {
                    LOGGER.log(Level.WARNING, ex, () -> "GET " + path + " failed");
                    return (T) fallback;
                });
    }
}
