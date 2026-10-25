/**
 * AI tools that let MCAgents answer a player's questions about their own cosmetics.
 *
 * <p>Pure Java only: nothing in this package may import a Bukkit, Paper, Spigot,
 * or Folia type. The tools read through {@link CosmeticToolPort}, which the
 * bukkit module implements, and reach MCAgents through
 * {@link MCAgentsToolAdapter}, which binds them to MCAgents' {@code AITool}
 * interface at runtime so this module never compiles against MCAgents.</p>
 */
package io.github.mcoriax.mcidentitycosmetic.tools;
