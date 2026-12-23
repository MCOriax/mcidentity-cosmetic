---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCIdentityCosmetic from one platform module, taking its shared code from MCLibs and MCIdentity 6.0.0, and keeping queued writes on shutdown; closes with release 0.7.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-22
---

# Optimize Plugin

**Status:** done, ships in 0.7.0

## Goal

Less code to maintain with the same behaviour: the build comes from the convention plugin, one platform module is left, code without a caller is gone, and code that MCLibs or the MCIdentity core already carries is used from there.

## Tasks

| # | Title | Branch | Scope |
|---|---|---|---|
| 1 | Build with the convention plugin only | `build/convention-plugin` | Gradle files, one `platforms/engine` module with the only resources |
| 2 | Use MCLibs and MCIdentity 6.0.0 for shared code | `refactor/single-responsibility` | Scheduler, AI tool, messages, storage start-up, worn profession, unused API |
| 3 | Keep queued writes on shutdown | `fix/shutdown-writes` | `common` storage backends |
| 4 | Release 0.7.0 | `release/0.7.0` | Version, changelog, human docs, closing this record |

## Progress

### Task 1: build/convention-plugin

- `io.github.mcengine.build-logic` 0.3.0 comes from the Gradle Plugin Portal and supplies the dependencies, `plugin.yml` expansion and shaded jar that each module configured before.
- `platforms/spigotmc`, `platforms/papermc` and `platforms/foliamc` are gone. Only the engine jar was ever shipped, and their copies of `config.yml` and the permissions were identical. The Folia scheduler moved to `platforms/engine`.
- `common` now exposes `api` to its consumers instead of hiding it.
- `exportJar` and `ENGINE_PLUGIN_JAR_PATH` are gone; the GitHub release ships the jar.
- The MongoDB driver is compiled against 5.7.0, the version `plugin.yml` downloads.
- `./gradlew build` passes. The engine jar holds the same `plugin.yml`, `config.yml` and classes as before, apart from the removed entry points. The 3 structure tests of those entry points went with them.

### Task 2: refactor/single-responsibility

- The connection retry got a test first, which passed on the old code.
- One plugin class, `MCIdentityCosmeticPlugin` in `bukkit`, replaces the abstract base, the engine entry point and both scheduler factories. `platforms/engine` holds only resources.
- The scheduler, chat messages, `agents` settings and the agent contract come from MCLibs; the database settings reader, connection retry, central client and worn profession from MCIdentity 6.0.0: [[0005-shared-code-from-mclibs-and-mcidentity]]. The copies are gone, with the tests that covered only them.
- `getCosmeticService`, which had no caller in any repository, is gone.
- Public API without a caller is gone: `ProfessionSource`, `ActiveProfession`, `Cosmetics.withSkin`, `withAura` and `MAX_AURA_LENGTH`, and the provider's `hasDatabase`, `getDatabase` and `shutdown`. `IMCIdentityCosmeticDB` now extends `CosmeticProvider` instead of repeating it.
- `./gradlew build` passes with 49 tests. The jar holds one `plugin.yml` and only this plugin's classes.

### Task 3: fix/shutdown-writes

- A stopping server lost the skin and aura changes that were still queued: the backends stopped their daemon threads without waiting. Two tests, one for SQLite and one for the central server, failed on the old code.
- The SQL and MongoDB backends now run on the core's `DatabaseWorker` and the central backend closes its `CentralStorageClient`; both wait a limited time. `DatabaseExecutor` is gone.
- Limits found and left as they are: [[known-issues]].
- `./gradlew build` passes with 51 tests.

### Task 4: release/0.7.0

- `project-version` is 0.7.0, with `wiki/logs/0/7/0/CHANGELOG.md`. The human docs describe the current modules, dependencies and settings again; they still named the removed platform modules, MCIdentity 4.0.0 and mocked database tests that do not exist.
- Nobody ran the jar on a live server. MySQL, PostgreSQL and MongoDB were not exercised.
