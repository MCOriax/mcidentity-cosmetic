package io.github.mcoriax.mcidentitycosmetic.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;

import java.util.List;

/** The operator tools: set or clear the skin or aura of a player, and read what a player wears. */
public final class CosmeticAdminTools {

    private CosmeticAdminTools() {
    }

    /**
     * @param port The server the tools use.
     * @return Every operator tool.
     */
    public static List<AgentTool> all(CosmeticToolPort port) {
        return List.of(
                new CosmeticAdminTool("set_skin", "Gives a player a skin, or clears it.",
                        "Base64 head texture of textures.minecraft.net, or clear",
                        (player, value) -> port.change(player, true, value), port),
                new CosmeticAdminTool("set_aura", "Gives a player an aura, or clears it.", "Aura code, or clear",
                        (player, value) -> port.change(player, false, value), port),
                new CosmeticAdminTool("get_player_cosmetics", "Shows what skin and aura a named player wears.", null,
                        (player, value) -> port.cosmetics(player).thenApply(GetMyCosmeticsTool::format)
                                .thenApply(text -> text.replace("Your cosmetics", "Cosmetics")), port));
    }
}
