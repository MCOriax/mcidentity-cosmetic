---
name: Project Status
description: Current state of the mcidentity-cosmetic repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2027-01-02
---

# Project Status

> [!abstract] Snapshot
> `mcidentity-cosmetic` is at version 0.17.0. It lets a player wear a skin (head texture) and an aura through the MCIdentity core plugin on SpigotMC, PaperMC and Folia from one universal jar, storing them in `identity_equipped_cosmetics`.

## Implemented Capabilities

- `MCIdentityCosmeticProvider`, the one API file, from the services manager: complete, see [[provider-contract]]
- Skin and aura storage keyed by player UUID: complete, see [[cosmetic-data-model]]
- Storage on SQLite, MySQL, PostgreSQL, MongoDB and the central server: complete, see [[storage-abstraction]]
- `/cosmetic` command with `info`, `skin`, `aura` and the menu, one permission node per subcommand: complete, see [[repository-map]]
- MCAgents AI tool `get_my_cosmetics` with its own permission node: complete, see [[hard-dependencies]]
- Self-contained skills: five under `skills/`, and the repository skills: complete
- Publish and Release workflows: complete, see [Publish a Release](../skills/publish-release/SKILL.md)
- `/cosmetic version check` and one check after every server start, through `PluginVersions` of MCLibs.
- `/cosmetic ask` and `/cosmetic chat`, and settings in the database of MCLibs: complete, see [[0008-settings-from-mclibs]]
- `/cosmetic log`, and every change in the event and audit log of MCLibs: complete, see [[2026-12-28-event-and-audit-log]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | not run since the move to core 9.0.0; tests pass in a JDK 21 stand-in | 2027-01-01 |

## Versions and Environment

- Project version 0.17.0: `project-version` in `gradle.properties`.
- MCLibs compiled against, 0.16.0: the module `build.gradle` files.
- Core plugin compiled against, 9.0.0: `mcidentity-core-version` in `gradle.properties`.
- Convention plugin `io.github.mcengine.build-logic` 0.5.1: `build.gradle` ([[gradle-multi-project-rules]]).
- Java 25 toolchain through the convention plugin.

## Last Change

- 2027-01-02: [[2027-01-02-player-cosmetics|Cosmetics of Other Players]]
- [[2027-01-01-core-without-professions|Core Without Professions]]
- 2026-12-28: [[2026-12-28-event-and-audit-log|Event and Audit Log]]
