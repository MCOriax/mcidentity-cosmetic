package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import io.github.mcoriax.mcidentitycosmetic.api.CosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Proves the worn profession in MCIdentity's memory gates every read and write,
 * and that a change saves only the field it names.
 */
class MCIdentityCosmeticServiceTest {

    private static final UUID PLAYER = UUID.randomUUID();

    private final Plugin plugin = mock(Plugin.class);
    private final Player player = mock(Player.class);
    private final CosmeticProvider provider = mock(CosmeticProvider.class);
    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
    private final MCIdentityCosmeticService service = new MCIdentityCosmeticService(plugin, scheduler, provider);

    @BeforeEach
    void setUp() {
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(mock(PluginManager.class));
        when(player.getUniqueId()).thenReturn(PLAYER);
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(eq(player), any());
    }

    @AfterEach
    void tearDown() {
        MCIdentityManager.removeSession(PLAYER);
    }

    private static void wear(String profession) {
        MCIdentityManager.cacheSession(new ActiveProfessionSession(PLAYER, profession, null, null, 20, 20, 20));
    }

    @Test
    void withoutAWornProfessionNothingIsReadOrSaved() {
        service.withActiveCosmetics(player, "Wear a profession.", cosmetics -> fail("nothing to show"));
        assertFalse(service.saveSkin(player, "texture").join());
        assertFalse(service.saveAura(player, "ember").join());

        verify(player).sendMessage(contains("Wear a profession."));
        verifyNoInteractions(provider);
    }

    @Test
    void cosmeticsAreReadByThePlayersUuid() {
        wear("miner");
        Cosmetics worn = new Cosmetics("texture", "ember");
        when(provider.getCosmetics(PLAYER)).thenReturn(CompletableFuture.completedFuture(worn));
        CompletableFuture<Cosmetics> shown = new CompletableFuture<>();

        service.withActiveCosmetics(player, "Wear a profession.", shown::complete);

        assertEquals(worn, shown.join());
    }

    @Test
    void aChangeSavesOnlyItsOwnField() {
        wear("miner");
        when(provider.saveSkin(PLAYER, "texture")).thenReturn(CompletableFuture.completedFuture(null));
        when(provider.saveAura(PLAYER, null)).thenReturn(CompletableFuture.completedFuture(null));

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);

            assertTrue(service.saveSkin(player, "texture").join());
            verify(provider).saveSkin(PLAYER, "texture");
            verifyNoMoreInteractions(provider);

            assertTrue(service.saveAura(player, null).join());
            verify(provider).saveAura(PLAYER, null);
            verifyNoMoreInteractions(provider);
        }
    }
}
