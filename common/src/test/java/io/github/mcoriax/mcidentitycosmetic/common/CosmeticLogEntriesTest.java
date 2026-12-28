package io.github.mcoriax.mcidentitycosmetic.common;

import io.github.mcengine.mclibs.api.log.LogEntry;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentitycosmetic.api.db.IMCIdentityCosmeticDB;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks which changes reach the log, and that nothing secret does. */
class CosmeticLogEntriesTest {

    private static final UUID PLAYER = new UUID(0, 1);

    private final List<String> written = new ArrayList<>();
    private final IMCIdentityCosmeticDB storage = PluginLog.to(this::write).observe(IMCIdentityCosmeticDB.class, fake(), CosmeticLogEntries::describe);
    private Object answer;

    @Test
    void changesAreWrittenAndReadsAreNot() {
        storage.saveSkin(PLAYER, "SECRET");
        storage.saveSkin(PLAYER, null);
        storage.saveAura(PLAYER, "flame");
        storage.saveAura(PLAYER, null);
        storage.getCosmetics(PLAYER);

        assertEquals(String.join("\n",
            "skin.changed player {result=done}",
            "skin.removed player {result=done}",
            "aura.changed player {aura=flame, result=done}",
            "aura.removed player {result=done}"), String.join("\n", written));
    }

    /** A storage that answers every call with {@link #answer}. */
    private IMCIdentityCosmeticDB fake() {
        return (IMCIdentityCosmeticDB) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IMCIdentityCosmeticDB.class},
            (proxy, method, arguments) -> method.getReturnType() == CompletableFuture.class
                ? CompletableFuture.completedFuture(answer) : answer);
    }

    private void write(LogEntry entry) {
        String player = PLAYER.equals(entry.playerId()) ? " player" : "";
        written.add(entry.type() + player + " " + entry.attributes());
    }
}
