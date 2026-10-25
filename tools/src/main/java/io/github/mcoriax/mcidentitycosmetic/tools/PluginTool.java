package io.github.mcoriax.mcidentitycosmetic.tools;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * A tool the MCAgents AI can call, described without depending on MCAgents.
 *
 * <p>This mirrors MCAgents' {@code io.github.mcpaimon.mcagents.tools.AITool}
 * contract method for method, except that {@link #execute} receives a
 * {@link ToolCaller} instead of MCAgents' {@code AIAccount}.
 * {@link MCAgentsToolAdapter} turns one into the other at runtime.</p>
 */
public interface PluginTool {

    /**
     * Gets the unique snake_case name the AI calls the tool by.
     *
     * @return The tool name.
     */
    String getName();

    /**
     * Gets what the tool does, written for the AI model.
     *
     * @return The tool description.
     */
    String getDescription();

    /**
     * Gets the JSON schema of the arguments the tool accepts.
     *
     * @return A valid JSON schema string.
     */
    String getParametersJsonSchema();

    /**
     * Gets the MCAgents category ids the tool belongs to.
     *
     * @return The category ids.
     */
    List<String> getCategories();

    /**
     * Runs the tool.
     *
     * <p>Implementations never throw and never complete exceptionally on a
     * handled failure: they complete with a message starting {@code Error:} that
     * the AI can relay to the player.</p>
     *
     * @param arguments The arguments parsed from the AI's call; never null.
     * @param caller    Who asked for the call; never null.
     * @return A future holding the text sent back to the AI.
     */
    CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller);
}
