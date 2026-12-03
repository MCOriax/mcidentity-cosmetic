---
name: Repository Map
description: Orientation for MCIdentityCosmetic, covering the modules, where the main classes live, the commands, the entry points and the tests.
---

# Repository Map

The "where is what" page. The module and package narrative for humans is
[`../../../wiki/information/architecture.md`](../../../wiki/information/architecture.md).

## What this is

MCIdentityCosmetic, an add-on to the core [MCIdentity](https://github.com/MCOriax/mcidentity)
plugin that lets a player wear a skin (head texture) and an aura, on SpigotMC, PaperMC and
Folia from one universal jar. Remote `MCOriax/mcidentity-cosmetic`, default branch
`master`, group `io.github.mcoriax`, Java 25.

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

## Commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile every module, run the tests, shade and export the jar. |
| `./gradlew :common:test` | Data-layer tests, the fastest useful loop. |
| `./gradlew :platforms:engine:shadowJar` | Build the universal jar. |
| `./gradlew publish` | Publish `api`, `common` and `bukkit`. |

Every build needs `GITHUB_ACTOR` and `GITHUB_TOKEN`
([`../../dependencies/gradle-multi-project-rules.md`](../../dependencies/gradle-multi-project-rules.md)).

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
`EnginePluginLinkingTest`. Human-facing instructions:
[`../../../wiki/guides/testing.md`](../../../wiki/guides/testing.md).
