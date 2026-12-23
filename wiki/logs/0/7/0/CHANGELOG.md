# Changelog — 0.7.0

**Released:** 2026-12-23

A smaller MCIdentityCosmetic with the same commands, permissions, settings and stored data.
The code it shared with other plugins now comes from the MCLibs plugin and from MCIdentity
6.0.0, which are both required. The published libraries lost parts nobody used.

## Added

- Tests for the storage connection retry, for a server stop with saves still queued, and for
  the plugin descriptor.

## Changed

- MCIdentityCosmetic needs MCLibs 0.1.0 and MCIdentity 6.0.0 or newer. On an older
  MCIdentity it logs one message and disables itself.
- The AI tool and `global` AI settings need MCAgents 7.0.0 or newer.
- A `central_server.url` that does not start with `http://` or `https://` disables the plugin
  with a message.
- A failed central server request logs one line instead of a stack trace.
- A menu or message for a player who has already left is dropped on SpigotMC and PaperMC too,
  as it was on Folia.
- `mcidentity-cosmetic-common` and `mcidentity-cosmetic-bukkit` bring the modules they build
  on with them, and `IMCIdentityCosmeticDB` extends `CosmeticProvider`.

## Removed

- The `agents.model` key of old `config.yml` files is no longer read. Use `agents.text`.
- From `mcidentity-cosmetic-api`: `ProfessionSource`, `ActiveProfession`,
  `Cosmetics.withSkin`, `Cosmetics.withAura` and `Cosmetics.MAX_AURA_LENGTH`.
- From `mcidentity-cosmetic-common`: `hasDatabase`, `getDatabase` and `shutdown` of
  `MCIdentityCosmeticProvider`.
- From `mcidentity-cosmetic-bukkit`: `AbstractMCIdentityCosmeticPlugin` with
  `getCosmeticService`, `AgentsSettings`, `DatabaseOptions`, `MCAgentsGlobal`, `Schedulers`,
  `Messages`, `MCIdentityProfessionSource` and `MCAgentsToolRegistrar`. The plugin class is now
  `MCIdentityCosmeticPlugin`; use MCLibs for the scheduler, messages and agent settings.
- The `exportJar` task and `ENGINE_PLUGIN_JAR_PATH`. Download the jar from the GitHub
  release, or take it from `platforms/engine/build/libs/` after a build.

## Fixed

- Stopping the server waits for skin and aura changes that are still being saved: up to ten
  seconds for a database, and the request timeout plus five seconds for the central server.
  Before, the last changes could be lost.

## Upgrading

1. Install MCLibs 0.1.0 or newer and MCIdentity 6.0.0 or newer.
2. If you use the AI tool, update MCAgents to 7.0.0 or newer.
3. If `config.yml` still has `agents.model`, move its value to `agents.text`.
4. If you use the `central` storage, check that `central_server.url` starts with `http://` or
   `https://`.
5. Replace the MCIdentityCosmetic jar and restart. Stored data is unchanged.
6. A plugin compiled against a removed class or method must be rebuilt without it.
