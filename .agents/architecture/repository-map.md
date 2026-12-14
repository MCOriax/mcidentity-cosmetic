---
name: Repository Map
description: Orientation for MCIdentityCosmetic, covering the modules, where the main classes live, the commands, the entry points and the tests.
tags:
  - agents/domain
  - area/architecture
related:
  - "[Build and Test MCIdentityCosmetic](../skills/build-and-test/SKILL.md)"
source-paths:
  - settings.gradle
  - platforms/
updated: 2026-12-05
---

# Repository Map

Where each class lives, the runtime entry points and the tests. Human narrative: `wiki/information/architecture.md`.

## Modules

| Module | Holds |
|---|---|
| `api` | `CosmeticProvider`, `ProfessionSource`, `db/IMCIdentityCosmeticDB`, and the `Cosmetics` and `ActiveProfession` records. |
| `common` | `MCIdentityCosmeticManager` (backend factory), `MCIdentityCosmeticProvider`, the backends under `db/` (`SQLiteDB`, `MySQLDB`, `PostgreSQLDB`, `MongoDB`, over `AbstractSqlCosmeticDB`, `AbstractServerSqlCosmeticDB`, `DatabaseExecutor` and `CosmeticSchema`), and `central/MCIdentityCosmeticCentralServer`. |
| `tools` | Pure-Java MCAgents AI tool `GetMyCosmeticsTool`, with `PluginTool`, `ToolCaller`, `CosmeticToolPort` and the reflective `MCAgentsToolAdapter`. Shaded, not published. |
| `bukkit` | `AbstractMCIdentityCosmeticPlugin` (lifecycle, dependency checks), `MCIdentityCosmeticService`, `commands/` (`MCIdentityCosmeticCommand` dispatching to one `CosmeticSubcommand` each), `gui/`, `listeners/`, `event/MCIdentityCosmeticSetEvent`, `permission/Permissions`, `storage/CosmeticStorage`, `config/` (`AgentsSettings`, `DatabaseOptions`, `MCAgentsGlobal`), `scheduler/Schedulers`, `identity/MCIdentityProfessionSource`, `bridge/mcagents/`. |
| `platforms:spigotmc`, `platforms:papermc` | `MCIdentityCosmeticPlugin` entry point. |
| `platforms:foliamc` | Entry point plus `scheduler/FoliaPlatformScheduler`. |
| `platforms:engine` | `MCIdentityCosmeticEnginePlugin` and `EngineSchedulers`: the universal jar that bundles everything above. |

Build and test commands are in [Build and Test MCIdentityCosmetic](../skills/build-and-test/SKILL.md). Every build needs `GITHUB_ACTOR` and `GITHUB_TOKEN` ([[gradle-multi-project-rules]]).

## Entry points

* Runtime: `MCIdentityCosmeticEnginePlugin`, the `main` in
  `platforms/engine/src/main/resources/plugin.yml`.
* Command: `/cosmetic` with the `info`, `skin` and `aura` subcommands and the menu; nodes
  under `mcoriax.mcidentity.cosmetic.*`, plus the legacy `mcidentitycosmetic.admin`.
* AI tool: `get_my_cosmetics`, node `mcoriax.mcidentity.cosmetic.tool.get_my_cosmetics`.
* Config: `config.yml` blocks `database`, `central_server` and `agents`.

## Tests

JUnit 5, run by `./gradlew build`: `api` (`CosmeticsTest`, `ActiveProfessionTest`), `common`
(`SQLiteCosmeticRoundTripTest`, `MCIdentityCosmeticManagerTest`,
`MCIdentityCosmeticCentralServerTest`), `tools` (`GetMyCosmeticsToolTest`,
`MCAgentsToolAdapterTest`, `ToolPermissionTest`), `bukkit` (command, permission, config and
`SharedSchedulerTest`), a `MCIdentityCosmeticPluginStructureTest` per platform and
`EnginePluginLinkingTest`. Human-facing test guide: `wiki/guides/testing.md`.
