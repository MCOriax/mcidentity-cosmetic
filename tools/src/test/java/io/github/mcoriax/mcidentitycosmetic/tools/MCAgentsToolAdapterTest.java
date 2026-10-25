package io.github.mcoriax.mcidentitycosmetic.tools;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link MCAgentsToolAdapter}.
 *
 * <p>MCAgents is not on the test classpath, so a local interface with the same
 * method shapes as its {@code AITool} stands in for it, and a record with the
 * same accessors stands in for its {@code AIAccount}.</p>
 */
class MCAgentsToolAdapterTest {

    /**
     * Same shape as MCAgents' {@code AITool}.
     */
    public interface FakeAITool {
        String getName();
        String getDescription();
        String getParametersJsonSchema();
        List<String> getCategories();
        CompletableFuture<String> execute(Map<String, Object> arguments, FakeAccount account);
    }

    /**
     * Same accessors as MCAgents' {@code AIAccount}.
     * @param accountType The caller type.
     * @param accountUuid The caller UUID.
     * @param platformId  Unused by the adapter.
     */
    public record FakeAccount(String accountType, String accountUuid, int platformId) {
    }

    /**
     * Echoes the caller it received.
     */
    private static class EchoTool implements PluginTool {
        @Override public String getName() { return "echo_tool"; }
        @Override public String getDescription() { return "Echoes the caller."; }
        @Override public String getParametersJsonSchema() { return "{\"type\":\"object\",\"properties\":{}}"; }
        @Override public List<String> getCategories() { return List.of("test"); }
        @Override public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
            return CompletableFuture.completedFuture(caller.accountType() + ":" + caller.accountUuid());
        }
    }

    @Test
    @DisplayName("The proxy forwards the descriptive methods")
    void testForwardsDescriptors() {
        FakeAITool tool = (FakeAITool) MCAgentsToolAdapter.create(FakeAITool.class, new EchoTool());

        assertEquals("echo_tool", tool.getName());
        assertEquals("Echoes the caller.", tool.getDescription());
        assertEquals(List.of("test"), tool.getCategories());
        assertTrue(tool.getParametersJsonSchema().startsWith("{"));
        assertEquals("MCAgentsTool[echo_tool]", tool.toString());
        // Proxy identity: equal to itself, never to another proxy of the same tool.
        Object self = tool;
        Object other = MCAgentsToolAdapter.create(FakeAITool.class, new EchoTool());
        assertTrue(tool.equals(self));
        assertFalse(tool.equals(other));
        assertEquals(System.identityHashCode(tool), tool.hashCode());
    }

    @Test
    @DisplayName("The account is turned into a caller")
    void testAccountBecomesCaller() {
        FakeAITool tool = (FakeAITool) MCAgentsToolAdapter.create(FakeAITool.class, new EchoTool());

        assertEquals("player:abc", tool.execute(Map.of(), new FakeAccount("player", "abc", 1)).join());
        assertEquals("null:null", tool.execute(null, null).join());
    }

    @Test
    @DisplayName("A throwing or failing tool becomes an error message")
    void testFailureBecomesMessage() {
        PluginTool throwing = new EchoTool() {
            @Override public CompletableFuture<String> execute(Map<String, Object> a, ToolCaller c) {
                throw new IllegalStateException("boom");
            }
        };
        PluginTool failing = new EchoTool() {
            @Override public CompletableFuture<String> execute(Map<String, Object> a, ToolCaller c) {
                return CompletableFuture.failedFuture(new IllegalStateException("boom"));
            }
        };

        for (PluginTool delegate : List.of(throwing, failing)) {
            FakeAITool tool = (FakeAITool) MCAgentsToolAdapter.create(FakeAITool.class, delegate);
            assertTrue(tool.execute(Map.of(), new FakeAccount("player", "abc", 1)).join().startsWith("Error:"));
        }
    }

    @Test
    @DisplayName("A loader without MCAgents fails to bind")
    void testMissingInterface() {
        assertThrows(ClassNotFoundException.class,
                () -> MCAgentsToolAdapter.create(getClass().getClassLoader(), new EchoTool()));
    }
}
