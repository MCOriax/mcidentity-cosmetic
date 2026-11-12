package io.github.mcoriax.mcidentitycosmetic.tools;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Exposes a {@link PluginTool} to MCAgents as an {@code AITool}.
 *
 * <p>MCAgents is an optional plugin and its tools artifact is not on this
 * build's classpath, so this class never names the {@code AITool} type at
 * compile time. It loads the interface from MCAgents' class loader at runtime
 * and answers it with a {@link Proxy} that forwards each call to the plugin
 * tool, turning MCAgents' {@code AIAccount} into a {@link ToolCaller} on the
 * way.</p>
 */
public final class MCAgentsToolAdapter {

    /**
     * Fully qualified name of MCAgents' tool interface. Held as a string so
     * naming it never loads it.
     */
    public static final String AI_TOOL_CLASS = "io.github.mcpaimon.mcagents.tools.AITool";

    private MCAgentsToolAdapter() {
    }

    /**
     * Loads MCAgents' {@code AITool} interface from the given class loader.
     *
     * @param mcagentsLoader The MCAgents plugin's class loader.
     * @return The interface.
     * @throws ClassNotFoundException when the loader does not provide it.
     * @throws IllegalArgumentException when the loaded type is not an interface.
     */
    public static Class<?> loadAiToolInterface(ClassLoader mcagentsLoader) throws ClassNotFoundException {
        Class<?> type = Class.forName(AI_TOOL_CLASS, false, Objects.requireNonNull(mcagentsLoader, "mcagentsLoader"));
        if (!type.isInterface()) {
            throw new IllegalArgumentException(AI_TOOL_CLASS + " is not an interface");
        }
        return type;
    }

    /**
     * Builds an {@code AITool} proxy from MCAgents' class loader.
     *
     * @param mcagentsLoader The MCAgents plugin's class loader.
     * @param tool           The tool to expose.
     * @return An instance of MCAgents' {@code AITool}.
     * @throws ClassNotFoundException when the loader does not provide the interface.
     */
    public static Object create(ClassLoader mcagentsLoader, PluginTool tool) throws ClassNotFoundException {
        return create(loadAiToolInterface(mcagentsLoader), tool);
    }

    /**
     * Builds a proxy implementing the given tool interface.
     *
     * @param aiToolInterface MCAgents' {@code AITool} interface, or any interface
     *                        with the same method shapes.
     * @param tool            The tool to expose.
     * @return An instance of {@code aiToolInterface} forwarding to {@code tool}.
     */
    public static Object create(Class<?> aiToolInterface, PluginTool tool) {
        Objects.requireNonNull(aiToolInterface, "aiToolInterface");
        Objects.requireNonNull(tool, "tool");
        return Proxy.newProxyInstance(aiToolInterface.getClassLoader(),
                new Class<?>[] {aiToolInterface}, new Handler(tool));
    }

    /**
     * Reads the caller off an MCAgents {@code AIAccount}.
     *
     * <p>Only {@code accountType()} and {@code accountUuid()} are read. Any
     * failure yields an empty caller, which every tool rejects: the binding fails
     * closed.</p>
     *
     * @param account The {@code AIAccount} MCAgents passed, or null.
     * @return The caller; never null.
     */
    public static ToolCaller toCaller(Object account) {
        if (account == null) {
            return new ToolCaller(null, null);
        }
        try {
            Object type = account.getClass().getMethod("accountType").invoke(account);
            Object uuid = account.getClass().getMethod("accountUuid").invoke(account);
            return new ToolCaller(type instanceof String s ? s : null, uuid instanceof String s ? s : null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return new ToolCaller(null, null);
        }
    }

    /**
     * Forwards the proxied interface's calls to the plugin tool.
     */
    private record Handler(PluginTool tool) implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            Object[] arguments = args == null ? new Object[0] : args;
            return switch (method.getName()) {
                case "getName" -> tool.getName();
                case "getDescription" -> tool.getDescription();
                case "getParametersJsonSchema" -> tool.getParametersJsonSchema();
                case "getPermission" -> tool.getPermission();
                case "getCategories" -> tool.getCategories();
                case "execute" -> execute(arguments);
                case "equals" -> arguments.length == 1 && proxy == arguments[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> "MCAgentsTool[" + tool.getName() + "]";
                default -> throw new UnsupportedOperationException(
                        "Unsupported tool method: " + method.getName());
            };
        }

        /**
         * Runs the tool, so that nothing it does can surface to MCAgents as an
         * exception.
         * @param arguments The proxied call's arguments: the argument map and the account.
         * @return A future holding the text sent back to the AI.
         */
        private CompletableFuture<String> execute(Object[] arguments) {
            Map<String, Object> toolArguments = arguments.length > 0 ? asArgumentMap(arguments[0]) : Map.of();
            ToolCaller caller = toCaller(arguments.length > 1 ? arguments[1] : null);
            try {
                CompletableFuture<String> result = tool.execute(toolArguments, caller);
                if (result == null) {
                    return CompletableFuture.completedFuture(failure());
                }
                return result.handle((text, error) -> error != null || text == null ? failure() : text);
            } catch (RuntimeException e) {
                return CompletableFuture.completedFuture(failure());
            }
        }

        /**
         * The message returned when the tool failed unexpectedly.
         * @return The error text.
         */
        private String failure() {
            return "Error: " + tool.getName() + " failed unexpectedly. Please try again later.";
        }

        /**
         * Narrows the untyped argument map MCAgents passes.
         * @param value The first proxied argument.
         * @return The argument map, or an empty map when absent.
         */
        @SuppressWarnings("unchecked")
        private static Map<String, Object> asArgumentMap(Object value) {
            return value instanceof Map<?, ?> map ? (Map<String, Object>) map : Map.of();
        }
    }
}
