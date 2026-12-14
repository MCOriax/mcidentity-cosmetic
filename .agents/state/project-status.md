---
name: Project Status
description: Current state of the mcidentity-cosmetic repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-05
---

# Project Status

> [!abstract] Snapshot
> `mcidentity-cosmetic` is at version 0.6.1. It lets a player wear a skin (head texture) and an aura through the MCIdentity core plugin on SpigotMC, PaperMC and Folia from one universal jar, storing them in `identity_equipped_cosmetics`.

## Implemented Capabilities

- Skin and aura storage keyed by player UUID: complete, see [[cosmetic-data-model]]
- Storage on SQLite, MySQL, PostgreSQL, MongoDB and the central server: complete, see [[storage-abstraction]]
- `/cosmetic` command with `info`, `skin`, `aura` and the menu, one permission node per subcommand: complete, see [[repository-map]]
- MCAgents AI tool `get_my_cosmetics` with its own permission node: complete, see [[hard-dependencies]]
- Publish and Release workflows: complete, see [Publish a Release](../skills/publish-release/SKILL.md)

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | not run | 2026-12-05 |

## Versions and Environment

- Project version 0.6.1: `project-version` in `gradle.properties`.
- Core plugin compiled against, 5.0.0: `mcidentity-core-version` in `gradle.properties`.
- Convention plugin `io.github.mcengine.build-logic` and Shadow 9.6.1: `build.gradle` ([[gradle-multi-project-rules]]).
- Java 25 toolchain through the convention plugin.

## Last Change

- [[2026-12-05-update-agent-docs|Update Agent Docs]]
