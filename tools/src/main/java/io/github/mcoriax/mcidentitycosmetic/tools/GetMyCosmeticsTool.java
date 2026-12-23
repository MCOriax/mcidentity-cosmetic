package io.github.mcoriax.mcidentitycosmetic.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

/**
 * {@code get_my_cosmetics}: tells a player which skin and aura they wear.
 *
 * <p>The AI-facing twin of {@code /cosmetic info}. It is read-only and only ever
 * reports the calling player's own cosmetics, so every player may use it by
 * default. It fails closed: a caller that is not an online player gets
 * an error, never someone else's data.</p>
 *
 * <p>The skin is reported as equipped or not, never as its texture: the value is
 * an opaque Base64 blob that means nothing to a player and is never logged in
 * full.</p>
 */
public final class GetMyCosmeticsTool implements AgentTool {

    /**
     * The tool name the AI calls.
     */
    public static final String NAME = "get_my_cosmetics";

    /**
     * The MCAgents category this tool is listed under.
     */
    public static final String CATEGORY = "cosmetics";

    /**
     * What {@link #CATEGORY} holds, written for the AI.
     */
    public static final String CATEGORY_DESCRIPTION = "Tools that report the skin and aura the player wears.";

    /**
     * The node a player needs before MCAgents offers them this tool.
     */
    static final String PERMISSION = "mcoriax.mcidentity.cosmetic.tool." + NAME;

    /**
     * Minecraft colour and format codes, in both the section-sign and the
     * ampersand spelling, stripped from an aura code before it is shown.
     */
    private static final Pattern FORMAT_CODES = Pattern.compile("(?i)[\u00A7&][0-9a-fk-orx]");

    private final CosmeticToolPort port;

    /**
     * @param port The bridge to the running plugin.
     */
    public GetMyCosmeticsTool(CosmeticToolPort port) {
        this.port = Objects.requireNonNull(port, "port");
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Shows the cosmetics the calling player wears: whether a"
                + " skin is equipped and which aura code is equipped, with the player's worn"
                + " profession. Read-only; only reports the calling player's own data. Takes no arguments.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return List.of(CATEGORY);
    }

    @Override
    public String getPermission() {
        return PERMISSION;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        UUID playerUuid = caller.playerUuid().orElse(null);
        if (playerUuid == null || !port.isOnlinePlayer(playerUuid)) {
            return CompletableFuture.completedFuture(
                    "Error: get_my_cosmetics is only available to an in-game player.");
        }

        String profession = port.wornProfession(playerUuid).orElse(null);
        if (profession == null) {
            return CompletableFuture.completedFuture(
                    "Error: You are not wearing a profession right now, so there are no cosmetics to show.");
        }

        CompletableFuture<Cosmetics> lookup;
        try {
            lookup = port.cosmetics(playerUuid);
        } catch (RuntimeException e) {
            lookup = CompletableFuture.failedFuture(e);
        }
        return lookup.handle((cosmetics, error) -> error != null
                ? "Error: Your cosmetics could not be read right now. Please try again later."
                : format(profession, cosmetics == null ? Cosmetics.NONE : cosmetics));
    }

    /**
     * Writes the answer the AI relays to the player.
     * @param profession The profession the player wears.
     * @param cosmetics  What the player wears.
     * @return The result text.
     */
    static String format(String profession, Cosmetics cosmetics) {
        String aura = cosmetics.hasAura() ? FORMAT_CODES.matcher(cosmetics.aura()).replaceAll("") : "";
        return "Your cosmetics (worn profession: " + profession + "):\n"
                + "- Skin: " + (cosmetics.hasSkin() ? "equipped" : "none (the profession default is used)") + "\n"
                + "- Aura: " + (aura.isBlank() ? "none" : aura);
    }
}
