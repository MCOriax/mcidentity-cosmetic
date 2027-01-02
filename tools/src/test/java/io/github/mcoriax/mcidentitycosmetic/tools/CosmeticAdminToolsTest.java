package io.github.mcoriax.mcidentitycosmetic.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The server gives a cosmetic as a reward, by naming the player. */
class CosmeticAdminToolsTest {

    private String changed;

    private final CosmeticToolPort port = new CosmeticToolPort() {
        @Override
        public boolean isOnlinePlayer(UUID playerUuid) {
            return true;
        }

        @Override
        public boolean isLoaded(UUID playerUuid) {
            return true;
        }

        @Override
        public CompletableFuture<Cosmetics> cosmetics(UUID playerUuid) {
            return CompletableFuture.completedFuture(Cosmetics.NONE);
        }

        @Override
        public Optional<UUID> findOnline(String nameOrUuid) {
            return "Alex".equals(nameOrUuid) ? Optional.of(new UUID(0, 1)) : Optional.empty();
        }

        @Override
        public CompletableFuture<String> change(UUID playerUuid, boolean skin, String value) {
            changed = skin + " " + value;
            return CompletableFuture.completedFuture("done");
        }
    };

    @Test
    void theServerSetsAndClearsByName() {
        List<AgentTool> tools = CosmeticAdminTools.all(port);
        AgentTool aura = tools.get(1);
        assertTrue(aura.needsConfirmation());
        assertTrue(aura.getCategories().contains(AgentTool.REWARD_CATEGORY));
        assertEquals("done", aura.execute(Map.of("player", "Alex", "value", "flame"), ToolCaller.SERVER).join());
        assertEquals("false flame", changed);
        aura.execute(Map.of("player", "Alex", "value", "clear"), ToolCaller.SERVER).join();
        assertEquals("false null", changed);
        changed = null;
        aura.execute(Map.of("player", "Nobody", "value", "flame"), ToolCaller.SERVER).join();
        aura.execute(Map.of("player", "Alex"), ToolCaller.SERVER).join();
        assertEquals(null, changed);
    }
}
