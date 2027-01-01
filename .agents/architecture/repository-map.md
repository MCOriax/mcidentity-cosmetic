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
  - bukkit/
updated: 2026-12-26
---

# Repository Map

Where each class lives, the runtime entry points and the tests. Human narrative: `wiki/information/architecture.md`.

## Modules

| Module | Holds |
|---|---|
| `api` | `db/IMCIdentityCosmeticDB` (the storage contract) and the `Cosmetics` record. |
| `common` | `MCIdentityCosmeticManager` (backend factory), `MCIdentityCosmeticProvider` (the one API file), `CosmeticValues` (what a skin and an aura may be), the backends under `db/` (`SQLiteDB`, `MySQLDB`, `PostgreSQLDB`, `MongoDB`, over `AbstractSqlCosmeticDB`, `AbstractServerSqlCosmeticDB` and `CosmeticSchema`), and `central/MCIdentityCosmeticCentralServer`. |
| `tools` | Pure-Java AI tool `GetMyCosmeticsTool` on the MCLibs agent contract, and `CosmeticToolPort`, what it needs from the server. Shaded, not published. |
| `bukkit` | `MCIdentityCosmeticLifecycle` (dependency check, start and stop order), `MCIdentityCosmeticService` (loaded-player check, chat messages, saves), `commands/` (`MCIdentityCosmeticCommand` dispatching to one `CosmeticSubcommand` each), `gui/`, `listeners/`, `event/MCIdentityCosmeticSetEvent`, `permission/Permissions`, `storage/CosmeticStorage`, `bridge/mcagents/BukkitCosmeticToolPort`. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |

Build and test commands are in [Build and Test MCIdentityCosmetic](../skills/build-and-test/SKILL.md). Every build needs `GITHUB_ACTOR` and `GITHUB_TOKEN` ([[gradle-multi-project-rules]]).

## Entry points

* Runtime: `MCIdentityCosmeticPlugin` in `bukkit`, the `main` in
  `bukkit/src/main/resources/plugin.yml`.
* Command: `/cosmetic` with the `info`, `skin` and `aura` subcommands and the menu; nodes
  under `mcoriax.mcidentity.cosmetic.*`, plus the legacy `mcidentitycosmetic.admin`.
* AI tool: `get_my_cosmetics`, node `mcoriax.mcidentity.cosmetic.tool.get_my_cosmetics`.
* Config: setting blocks `database` and `central_server`.

## Tests

JUnit 5, run by `./gradlew build`: `api` (`CosmeticsTest`), `common`
(`SQLiteCosmeticRoundTripTest`, `MCIdentityCosmeticManagerTest`,
`MCIdentityCosmeticCentralServerTest`, `MCIdentityCosmeticProviderTest`, `CosmeticValuesTest`), `tools` (`GetMyCosmeticsToolTest`)
and `bukkit` (`MCIdentityCosmeticServiceTest`, `CosmeticStorageTest`, `PluginLinkingTest`,
`PluginDescriptorTest`, and the command and permission tests). Human-facing test guide: `wiki/guides/testing.md`.
