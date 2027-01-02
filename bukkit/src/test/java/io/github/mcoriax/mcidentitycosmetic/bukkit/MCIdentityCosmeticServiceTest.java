package io.github.mcoriax.mcidentitycosmetic.bukkit;

import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService.SaveResult;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * Proves a loaded player in MCIdentity gates every read and write,
 * and that a change saves only the field it names.
 */
class MCIdentityCosmeticServiceTest {

    private static final UUID PLAYER = UUID.randomUUID();

    private final Plugin plugin = mock(Plugin.class);
    private final Player player = mock(Player.class);
    private final MCIdentityCosmeticProvider provider = mock(MCIdentityCosmeticProvider.class);
    private final MCIdentityProvider identity = mock(MCIdentityProvider.class);
    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
    private final PlayerAlerts alerts = mock(PlayerAlerts.class);
    private final MCIdentityCosmeticService service = new MCIdentityCosmeticService(plugin, scheduler, identity, provider, alerts);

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

    private void load() {
        when(identity.isLoaded(PLAYER)).thenReturn(true);
    }

    @Test
    void whileNotLoadedNothingIsReadOrSaved() {
        service.withActiveCosmetics(player, cosmetics -> fail("nothing to show"));
        assertEquals(SaveResult.REFUSED, service.saveSkin(player, "texture").join());
        assertEquals(SaveResult.REFUSED, service.saveAura(player, "ember").join());

        verify(player).sendMessage(contains("still loading"));
        verifyNoInteractions(provider);
    }

    @Test
    void cosmeticsAreReadByThePlayersUuid() {
        load();
        Cosmetics worn = new Cosmetics("texture", "ember");
        when(provider.getCosmetics(PLAYER)).thenReturn(CompletableFuture.completedFuture(worn));
        CompletableFuture<Cosmetics> shown = new CompletableFuture<>();

        service.withActiveCosmetics(player, shown::complete);

        assertEquals(worn, shown.join());
    }

    @Test
    void aChangeSavesOnlyItsOwnField() {
        load();
        when(provider.saveSkin(PLAYER, "texture")).thenReturn(CompletableFuture.completedFuture(null));
        when(provider.saveAura(PLAYER, null)).thenReturn(CompletableFuture.completedFuture(null));

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);

            assertEquals(SaveResult.SAVED, service.saveSkin(player, "texture").join());
            verify(provider).saveSkin(PLAYER, "texture");
            verifyNoMoreInteractions(provider);

            assertEquals(SaveResult.SAVED, service.saveAura(player, null).join());
            verify(provider).saveAura(PLAYER, null);
            verifyNoMoreInteractions(provider);
        }
    }

    @Test
    void aSecondChangeWaitsAndAFailedOneIsReported() {
        load();
        CompletableFuture<Void> write = new CompletableFuture<>();
        when(provider.saveAura(PLAYER, "ember")).thenReturn(write);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);

            CompletableFuture<SaveResult> first = service.saveAura(player, "ember");
            assertEquals(SaveResult.CHANGE_PENDING, service.saveAura(player, "ember").join());

            write.completeExceptionally(new IllegalStateException("down"));
            assertEquals(SaveResult.STORAGE_FAILED, first.join());
            assertEquals(SaveResult.STORAGE_FAILED, service.saveAura(player, "ember").join());
        }
    }

    @Test
    void onlyAChangeBySomebodyElseIsToldToThePlayer() {
        when(identity.isLoaded(PLAYER)).thenReturn(true);
        when(provider.saveAura(any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(eq(player), any(), any());

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            service.saveAura(player, "flame").join();
            verifyNoInteractions(alerts);

            service.saveOf(player, false, "flame").join();
            verify(alerts).good(PLAYER, "cosmetic_changed", "You got a new aura.");
            service.saveOf(player, false, null).join();
            verify(alerts).warning(PLAYER, "cosmetic_changed", "Your aura was taken off.");

            when(identity.isLoaded(PLAYER)).thenReturn(false);
            assertEquals(SaveResult.REFUSED, service.saveOf(player, false, "flame").join());
            verifyNoMoreInteractions(alerts);
        }
    }
}
