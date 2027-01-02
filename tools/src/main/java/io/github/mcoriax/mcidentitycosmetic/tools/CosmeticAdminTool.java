package io.github.mcoriax.mcidentitycosmetic.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;

/**
 * An operator tool about the cosmetics of a named player. It takes the player as an argument, so the server can
 * run a change as a reward. A change waits for a confirmation.
 */
final class CosmeticAdminTool implements AgentTool {

    static final String FAILED = "Error: Cosmetics could not be read or changed right now.";

    private final String name;
    private final String description;
    private final String valueDescription;
    private final BiFunction<UUID, String, CompletableFuture<String>> action;

    /**
     * @param valueDescription What the {@code value} argument holds, or null for a tool that only reads.
     */
    CosmeticAdminTool(String name, String description, String valueDescription,
                      BiFunction<UUID, String, CompletableFuture<String>> action, CosmeticToolPort port) {
        this.name = name;
        this.description = description;
        this.valueDescription = valueDescription;
        this.action = action;
        this.port = port;
    }

    private final CosmeticToolPort port;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getParametersJsonSchema() {
        String player = "\"player\":{\"type\":\"string\",\"description\":\"Name or UUID of an online player\"}";
        if (valueDescription == null) {
            return "{\"type\":\"object\",\"properties\":{" + player + "},\"required\":[\"player\"],"
                    + "\"additionalProperties\":false}";
        }
        return "{\"type\":\"object\",\"properties\":{" + player + ",\"value\":{\"type\":\"string\","
                + "\"description\":\"" + valueDescription + "\"}},\"required\":[\"player\",\"value\"],"
                + "\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return valueDescription == null ? List.of(GetMyCosmeticsTool.CATEGORY)
                : List.of(GetMyCosmeticsTool.CATEGORY, AgentTool.REWARD_CATEGORY);
    }

    @Override
    public String getPermission() {
        return "mcoriax.mcidentity.cosmetic.tool." + name;
    }

    @Override
    public boolean needsConfirmation() {
        return valueDescription != null;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        Object player = arguments.get("player");
        Object value = arguments.get("value");
        if (player == null || valueDescription != null && (value == null || value.toString().isBlank())) {
            return CompletableFuture.completedFuture("Error: " + name + " needs every argument of its schema.");
        }
        try {
            UUID target = port.findOnline(player.toString().trim()).orElse(null);
            if (target == null) {
                return CompletableFuture.completedFuture("Error: that player is not online.");
            }
            String text = value == null || value.toString().trim().equalsIgnoreCase("clear") ? null : value.toString().trim();
            return action.apply(target, text).exceptionally(error -> FAILED);
        } catch (RuntimeException e) {
            return CompletableFuture.completedFuture(FAILED);
        }
    }
}
