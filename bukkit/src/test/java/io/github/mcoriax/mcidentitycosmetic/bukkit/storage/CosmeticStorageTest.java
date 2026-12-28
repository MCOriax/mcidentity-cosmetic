package io.github.mcoriax.mcidentitycosmetic.bukkit.storage;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformTask;
import io.github.mcengine.mclibs.common.log.PluginLog;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Proves the storage keeps trying to connect until the database answers, against a
 * real SQLite file whose folder is missing at first.
 */
class CosmeticStorageTest {

    private static final AgentAccess AGENTS = new AgentAccess(new AgentsSettings(null, null), Optional::empty);

    private static final long WAIT_MILLIS = 10_000L;

    @TempDir
    File folder;

    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
    private final PlatformTask ticker = mock(PlatformTask.class);
    private final Logger logger = Logger.getAnonymousLogger();
    private final List<String> messages = new CopyOnWriteArrayList<>();
    private CosmeticStorage storage;

    @BeforeEach
    void setUp() {
        when(scheduler.runAsyncTimer(any(), anyLong(), anyLong())).thenReturn(ticker);
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override public void publish(LogRecord entry) { messages.add(entry.getMessage()); }
            @Override public void flush() { }
            @Override public void close() { }
        });
        storage = new CosmeticStorage(scheduler, logger, PluginLog.to(entry -> { }));
    }

    @AfterEach
    void tearDown() {
        storage.stop();
    }

    private boolean start(String type, String file) {
        YamlConfiguration config = new YamlConfiguration();
        config.set("database.type", type);
        config.set("database.sqlite.file", file);
        return storage.start(config, folder, AGENTS);
    }

    private Runnable tick() {
        ArgumentCaptor<Runnable> tick = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).runAsyncTimer(tick.capture(), anyLong(), anyLong());
        return tick.getValue();
    }

    private void awaitMessages(int count) throws InterruptedException {
        long deadline = System.currentTimeMillis() + WAIT_MILLIS;
        while (messages.size() < count && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertEquals(count, messages.size(), messages.toString());
    }

    @Test
    void connectsAtOnceWhenTheDatabaseAnswers() {
        assertTrue(start("sqlite", "cosmetics.db"));

        verify(ticker, timeout(WAIT_MILLIS)).cancel();
        assertTrue(storage.isInitialized());
    }

    @Test
    void retriesUntilTheDatabaseAnswers() throws InterruptedException {
        assertTrue(start("sqlite", "later/cosmetics.db"));
        awaitMessages(1);
        assertTrue(messages.getFirst().endsWith("Retrying in 10 seconds..."), messages.toString());
        assertFalse(storage.isInitialized());
        verify(ticker, never()).cancel();

        assertTrue(new File(folder, "later").mkdir());
        long deadline = System.currentTimeMillis() + WAIT_MILLIS;
        while (!storage.isInitialized() && System.currentTimeMillis() < deadline) {
            tick().run();
            Thread.sleep(10);
        }

        verify(ticker, timeout(WAIT_MILLIS)).cancel();
        assertTrue(storage.isInitialized());
        awaitMessages(2);

        tick().run();
        assertEquals(2, messages.size(), "a connected storage is left alone");
    }

    @Test
    void anEmptyConfigUsesTheDefaultSqliteFile() {
        assertTrue(storage.start(new YamlConfiguration(), folder, AGENTS));

        verify(ticker, timeout(WAIT_MILLIS)).cancel();
        assertTrue(new File(folder, "mcidentitycosmetic.db").isFile());
    }

    @Test
    void stoppingEndsTheRetries() throws InterruptedException {
        assertTrue(start("sqlite", "never/cosmetics.db"));
        awaitMessages(1);

        storage.stop();

        verify(ticker).cancel();
    }

    @Test
    void refusesAnUnknownType() {
        assertFalse(start("cassandra", "cosmetics.db"));

        assertTrue(messages.getFirst().startsWith("Unknown database type: cassandra"), messages.toString());
        verifyNoInteractions(scheduler);
    }
}
