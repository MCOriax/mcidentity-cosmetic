package io.github.mcoriax.mcidentitycosmetic.tools;

import io.github.mcoriax.mcidentitycosmetic.api.model.ActiveProfession;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link GetMyCosmeticsTool}.
 */
class GetMyCosmeticsToolTest {

    private static final UUID PLAYER = UUID.randomUUID();

    /**
     * A port with one online player wearing one profession.
     * @param worn      What the player wears, or null for none.
     * @param cosmetics What the player wears.
     * @return The port.
     */
    private static CosmeticToolPort port(ActiveProfession worn, CompletableFuture<Cosmetics> cosmetics) {
        return new CosmeticToolPort() {
            @Override public boolean isOnlinePlayer(UUID playerUuid) { return PLAYER.equals(playerUuid); }
            @Override public Optional<ActiveProfession> activeProfession(UUID playerUuid) {
                return PLAYER.equals(playerUuid) ? Optional.ofNullable(worn) : Optional.empty();
            }
            @Override public CompletableFuture<Cosmetics> cosmetics(UUID playerUuid) {
                assertEquals(PLAYER, playerUuid, "looked up by the player UUID");
                return cosmetics;
            }
        };
    }

    private static String run(CosmeticToolPort port, ToolCaller caller) {
        return new GetMyCosmeticsTool(port).execute(Map.of(), caller).join();
    }

    @Test
    @DisplayName("Reports the player's skin and aura")
    void testReportsCosmetics() {
        CosmeticToolPort port = port(new ActiveProfession(PLAYER, "Mage"),
                CompletableFuture.completedFuture(new Cosmetics("texture", "&cflame")));

        String result = run(port, new ToolCaller("player", PLAYER.toString()));

        assertTrue(result.contains("profession: mage"), result);
        assertTrue(result.contains("Skin: equipped"), result);
        assertTrue(result.contains("Aura: flame"), result);
        assertFalse(result.contains("texture"), "the skin blob is never returned");
    }

    @Test
    @DisplayName("Rejects a caller that is not an online player")
    void testRejectsNonPlayer() {
        CosmeticToolPort port = port(new ActiveProfession(PLAYER, "mage"),
                CompletableFuture.completedFuture(Cosmetics.NONE));

        for (ToolCaller caller : new ToolCaller[] {
                new ToolCaller("server", PLAYER.toString()),
                new ToolCaller("player", UUID.randomUUID().toString()),
                new ToolCaller("player", "not-a-uuid"),
                new ToolCaller(null, null)}) {
            assertTrue(run(port, caller).endsWith("only available to an in-game player."), caller.toString());
        }
    }

    @Test
    @DisplayName("No worn profession and a storage failure both become errors")
    void testErrors() {
        ToolCaller caller = new ToolCaller("PLAYER", PLAYER.toString());

        assertTrue(run(port(null, CompletableFuture.completedFuture(Cosmetics.NONE)), caller)
                .startsWith("Error: You are not wearing a profession"));
        assertTrue(run(port(new ActiveProfession(PLAYER, null),
                CompletableFuture.failedFuture(new IllegalStateException("down"))), caller)
                .startsWith("Error: Your cosmetics could not be read"));
    }

    @Test
    @DisplayName("The schema is a JSON object schema taking no arguments")
    void testSchema() {
        String schema = new GetMyCosmeticsTool(port(null, null)).getParametersJsonSchema();

        assertEquals("{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}", schema);
        assertTrue(GetMyCosmeticsTool.NAME.matches("[a-z]+(_[a-z]+)*"));
    }
}
