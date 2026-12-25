package io.github.mcoriax.mcidentitycosmetic.common.central;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises {@link MCIdentityCosmeticCentralServer} against a stub HTTP server,
 * verifying the request lines, JSON payloads and response parsing of the
 * cosmetic endpoints. The transport itself is covered by the core plugin's tests.
 */
class MCIdentityCosmeticCentralServerTest {

    /**
     * One request captured by the stub server.
     * @param method The HTTP method.
     * @param path The request path.
     * @param body The request body.
     */
    record CapturedRequest(String method, String path, String body) {}

    /**
     * The stub server standing in for the central server.
     */
    private HttpServer server;

    /**
     * Requests received by the stub server, in arrival order.
     */
    private final ConcurrentLinkedQueue<CapturedRequest> requests = new ConcurrentLinkedQueue<>();

    /**
     * How long the stub waits before it answers.
     */
    private volatile long responseDelayMillis;

    /**
     * Whether the stub refuses every request.
     */
    private volatile boolean refuses;

    /**
     * Client under test, pointed at the stub server.
     */
    private MCIdentityCosmeticCentralServer client;

    /**
     * Starts a stub that records each request and answers the read paths.
     * @throws IOException If the stub cannot bind.
     */
    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String path = exchange.getRequestURI().getPath();
            requests.add(new CapturedRequest(exchange.getRequestMethod(), path, body));
            try {
                Thread.sleep(responseDelayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            String response = respond(exchange.getRequestMethod(), path);
            int status = refuses ? 500 : path.equals("/health") || !response.isEmpty() ? 200 : 204;
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, status == 204 ? -1 : bytes.length);
            if (status != 204) {
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            }
            exchange.close();
        });
        server.start();
        client = new MCIdentityCosmeticCentralServer("http://127.0.0.1:" + server.getAddress().getPort(), "secret", 5);
    }

    /**
     * Answers the stub's read paths.
     * @param method The HTTP method.
     * @param path The request path.
     * @return The JSON response body, empty for writes.
     */
    private static String respond(String method, String path) {
        return path.endsWith("/cosmetics") && method.equals("GET") ? "{\"skin\":\"steve\",\"aura\":null}" : "";
    }

    /**
     * Stops the stub.
     */
    @AfterEach
    void tearDown() {
        client.shutdown();
        server.stop(0);
    }

    /**
     * The schema check is the health probe.
     * @throws Exception On a transport failure.
     */
    @Test
    void initializeSchemaChecksHealth() throws Exception {
        client.initializeSchema().get();
        assertEquals("/health", requests.peek().path());
    }

    /**
     * Returns the first captured request with the given method.
     * @param method The HTTP method.
     * @return The captured request.
     */
    private CapturedRequest first(String method) {
        return requests.stream().filter(r -> r.method().equals(method)).findFirst().orElseThrow();
    }

    /**
     * Reading cosmetics parses skin and aura, mapping JSON null to null.
     * @throws Exception On a transport failure.
     */
    @Test
    void getCosmeticsParsesSkinAndAura() throws Exception {
        Cosmetics cosmetics = client.getCosmetics(UUID.randomUUID()).get();
        assertEquals("steve", cosmetics.skin());
        assertNull(cosmetics.aura());
    }

    /**
     * Saving a skin sends only the skin field, so an aura is never cleared.
     * @throws Exception On a transport failure.
     */
    @Test
    void saveSkinSendsOnlyTheSkin() throws Exception {
        UUID identity = UUID.randomUUID();
        client.saveSkin(identity, "alex").get();
        CapturedRequest put = first("PUT");
        assertEquals("/v1/identities/" + identity + "/cosmetics", put.path());
        JsonObject json = JsonParser.parseString(put.body()).getAsJsonObject();
        assertEquals("alex", json.get("skin").getAsString());
        assertFalse(json.has("aura"));
    }

    /**
     * Saving an aura sends only the aura field.
     * @throws Exception On a transport failure.
     */
    @Test
    void saveAuraSendsOnlyTheAura() throws Exception {
        UUID identity = UUID.randomUUID();
        client.saveAura(identity, "flame").get();
        JsonObject json = JsonParser.parseString(first("PUT").body()).getAsJsonObject();
        assertEquals("flame", json.get("aura").getAsString());
        assertFalse(json.has("skin"));
    }

    /**
     * A write the server refused is not reported as done.
     */
    @Test
    void aRefusedWriteFails() {
        refuses = true;
        assertThrows(CompletionException.class, () -> client.saveSkin(UUID.randomUUID(), "alex").join());
    }

    /**
     * Shutdown waits for a request that is still on its way.
     */
    @Test
    void shutdownWaitsForARunningWrite() {
        responseDelayMillis = 500;
        CompletableFuture<Void> write = client.saveSkin(UUID.randomUUID(), "alex");

        client.shutdown();

        assertTrue(write.isDone());
        assertEquals("PUT", first("PUT").method());
    }
}
