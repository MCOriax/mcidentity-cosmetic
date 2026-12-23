package io.github.mcoriax.mcidentitycosmetic.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentitycosmetic.bukkit.MCIdentityCosmeticService;
import io.github.mcoriax.mcidentitycosmetic.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Proves each {@code /cosmetic} subcommand refuses a sender who lacks its own
 * node before it touches the service.
 */
class MCIdentityCosmeticCommandTest {

    private MCIdentityCosmeticService service;
    private MCIdentityCosmeticCommand executor;
    private Player player;

    @BeforeEach
    void setUp() {
        service = mock(MCIdentityCosmeticService.class);
        executor = new MCIdentityCosmeticCommand(mock(PlatformScheduler.class), service);
        // A mocked player holds no node at all.
        player = mock(Player.class);
    }

    /**
     * Runs {@code /cosmetic} with the given arguments.
     * @param args The arguments.
     */
    private void run(String... args) {
        assertTrue(executor.onCommand(player, mock(Command.class), "cosmetic", args));
    }

    @Test
    void skinWithoutItsNodeNeverSaves() {
        run("skin", "abc");
        verify(service, never()).saveSkin(any(), any());
        verify(player, never()).hasPermission(Permissions.ADMIN);
    }

    @Test
    void auraWithoutItsNodeNeverSaves() {
        run("aura", "flame");
        verify(service, never()).saveAura(any(), any());
    }

    @Test
    void infoAndMenuWithoutTheirNodesNeverReadTheIdentity() {
        run("info");
        run();
        verifyNoInteractions(service);
    }
}
