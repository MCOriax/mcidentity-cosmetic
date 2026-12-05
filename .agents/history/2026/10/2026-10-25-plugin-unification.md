---
name: 2026-10-25 Plugin Unification
description: Record of the cross-plugin unification, shared Publish/Release workflows from MCEngine/actions, Minecraft 26.3 support, and a tools/ sub-project for MCAgents.
tags:
  - agents/history
  - area/tasks
date: 2026-10-25
---

# 2026-10-25 Plugin Unification

*Opened on project version 0.0.0. The version is unchanged by this work.*
*Closed on version 0.1.0.*

## Goal

Every MCEngine-family plugin releases the same way, builds against the latest Minecraft
release, and exposes its features to MCAgents as AI tools — without each repository
carrying its own copy of the logic.

## Objective

* `.github/workflows/publish.yml` and `release.yml` exist here and only call the shared
  workflows in `MCEngine/actions`.
* The platform modules compile against the Minecraft 26.3 server APIs, and
  `./gradlew build` passes.
* A `tools/` sub-project at the repository root provides MCAgents `AITool`s, following
  `MCPaimon/mcagents/TOOL_CREATOR.md`.

## Detail and constraints

* The `platforms/engine` universal-jar architecture from MCIdentity is already in place
  here (engine bundles spigotmc, papermc and foliamc and picks the scheduler at runtime),
  so no structural change is made to it.
* `project-version` is not bumped and no `wiki/logs/` directory is created, so there is
  no release task in this chain.
  *Note: the owner later approved a release, so Task 6 cuts version 0.1.0.*
* The same branch names are used in every plugin repository; `MCEngine/actions` merges
  first, and the tools task waits for `MCPaimon/mcagents`.

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Task record | `chore/plugin-unification-plan` | #21 |
| 2 | Shared Publish and Release callers | `ci/release-workflows` | #22 |
| 2a | Release package access follow-up | `fix/release-package-access` | #23 |
| 3 | Minecraft 26.3 support | `build/minecraft-26-3` | #24 |
| 4 | MCAgents tools sub-project | `feat/agent-tools` | #25 |
| 5 | Publish only after a release branch merges | `ci/release-branch-gate` | #26 |
| 6 | Release 0.1.0 | `release/0.1.0` | #27 |

## Entries

### Task 1 — chore/plugin-unification-plan

Record created before any of the work, with the task list above. Nothing else changed.

### Task 2 — ci/release-workflows

Added `.github/workflows/publish.yml` and `release.yml` as thin callers of
`MCEngine/actions` (merged there first). Release attaches `MCIdentityCosmetic-{version}.jar` from
`platforms/engine`.
The next task depends on nothing from this one.

### Task 2 follow-up — fix/release-package-access

The shared workflows now pass the package token to every Gradle step
(MCEngine/actions#2), and their Release build asks for `packages: read`, so the
Release caller grants it. Without it the run failed to start.

### Task 3 — build/minecraft-26-3

The spigot, paper and folia APIs moved to the 26.3 line (spigot `26.3-R0.1-SNAPSHOT`,
paper `26.3.build`, folia `26.3.build.5-alpha`, because Folia has no stable 26.3 build
yet). The engine layout already matched MCIdentity, so nothing structural changed.
`./gradlew build` passes locally.

* `org.jetbrains:annotations` is now declared `compileOnly` in `bukkit`, because spigot-api 26.3 no longer puts it on the compile classpath.

### Task 4 — feat/agent-tools

Added the pure Java `tools` module (`mcidentity-cosmetic-tools`, depends on `api` only)
with one read-only player tool, `get_my_cosmetics`: the profession of the caller's
active identity, whether a skin is equipped, and the aura code. It rejects any caller
that is not an online player and never returns the skin blob.

* MCAgents is bound by reflection, not by `io.github.mcpaimon:mcagents-tools`: the
  local `PluginTool` mirrors `AITool`, and `MCAgentsToolAdapter` exposes it as a
  `java.lang.reflect.Proxy` of the `AITool` loaded from MCAgents' class loader.
* `bukkit/bridge/mcagents` holds the port implementation and `MCAgentsToolRegistrar`,
  called at the end of `onEnable`; it also registers the `cosmetics` category.
* `bukkit` takes `tools` as `implementation` (not `api`), so the published bukkit
  module's API is unchanged; the engine jar bundles it. `tools` is not published.
* Every `plugin.yml` softdepends on `MCAgents`. Documented in `wiki/reference/ai-tools.md`.
* Left: MCAgents has no unregister, so after a plugin reload the first registration
  (bound to the old, disabled plugin instance) stays and answers every call with an
  error until MCAgents restarts too.

### Task 5 — ci/release-branch-gate

Publish now triggers on a merged `release/{version}` pull request into `master` instead
of every push; `workflow_dispatch` on `master` stays as a retry. Release follows Publish
runs on `release/**` and `master`. The logic that checks `{version}` against the merged
`project-version` lives in the shared workflow (MCEngine/actions#3); the callers here
only changed their triggers.

### Task 6 — release/0.1.0

`project-version` moved from 0.0.0 to 0.1.0 with the owner's approval, and
`wiki/logs/0/1/0/CHANGELOG.md` records everything merged since the repository began,
including Task 5. `.agents/index/logs-index.md` and the repository state were updated.
Merging this branch is what triggers the first Publish and Release.

## Status

**Done.** Every task landed or is open for review; the chain closes on version 0.1.0.
