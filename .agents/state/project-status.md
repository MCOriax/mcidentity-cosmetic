---
name: Project Status
description: Current state of the mcidentity-cosmetic repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-23
---

# Project Status

> [!abstract] Snapshot
> `mcidentity-cosmetic` is at version 0.7.0. It lets a player wear a skin (head texture) and an aura through the MCIdentity core plugin on SpigotMC, PaperMC and Folia from one universal jar, storing them in `identity_equipped_cosmetics`.

## Implemented Capabilities

- Skin and aura storage keyed by player UUID: complete, see [[cosmetic-data-model]]
- Storage on SQLite, MySQL, PostgreSQL, MongoDB and the central server: complete, see [[storage-abstraction]]
- `/cosmetic` command with `info`, `skin`, `aura` and the menu, one permission node per subcommand: complete, see [[repository-map]]
- MCAgents AI tool `get_my_cosmetics` with its own permission node: complete, see [[hard-dependencies]]
- Publish and Release workflows: complete, see [Publish a Release](../skills/publish-release/SKILL.md)

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | pass, 51 tests | 2026-12-23 |

## Versions and Environment

- Project version 0.7.0: `project-version` in `gradle.properties`.
- MCLibs compiled against, 0.1.0: the module `build.gradle` files.
- Core plugin compiled against, 6.0.0: `mcidentity-core-version` in `gradle.properties`.
- Convention plugin `io.github.mcengine.build-logic` 0.3.0: `build.gradle` ([[gradle-multi-project-rules]]).
- Java 25 toolchain through the convention plugin.

## Last Change

- [[2026-12-23-skills-repository-name|Skills Repository Name]]
