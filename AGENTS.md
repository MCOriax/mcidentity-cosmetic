---
name: Agent Entry File
description: Entry point for AI agents working in mcidentity-cosmetic. Summarizes the repository and links to detailed docs, skills, current state, and history.
tags:
  - agents/entry
updated: 2026-12-24
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md` and `wiki/`.

`mcidentity-cosmetic` builds MCIdentityCosmetic, an add-on to the MCIdentity core plugin. It lets a player wear a skin (head texture) and an aura on SpigotMC, PaperMC and Folia from one universal jar, and owns one table, `identity_equipped_cosmetics`.

## Tech Stack

- Java 25 toolchain, Gradle multi-project with the committed wrapper (`gradlew`, `settings.gradle`)
- Shared build logic from `io.github.mcengine.build-logic` 0.5.1, which also brings Shadow (`build.gradle`)
- Storage: SQLite (default), MySQL, PostgreSQL, MongoDB and the central server
- Version 0.19.0 in `project-version` of `gradle.properties`, group `io.github.mcoriax`

## Repository Map

| Path | Purpose |
|------|---------|
| `api/` | Pure Java contracts and records. Published. |
| `common/` | `MCIdentityCosmeticProvider` (the one API file), storage backends, central server client. Published. |
| `tools/` | AI tool on the MCLibs agent contract. Bundled, not published. |
| `bukkit/` | The plugin on every server: entry point, commands, GUI, listeners. Published. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |
| `.github/workflows/` | `publish.yml` and `release.yml`. |
| `skills/` | Published skills for developers of other plugins, one job per folder. |
| `wiki/` | Human documentation and release logs. |

## Key Boundaries

- `MCIdentityCosmeticProvider` is the whole API and only delegates; commands, menus and tools go through it. See [Decision 0006](.agents/decisions/0006-one-api-file.md).
- `MCIdentityCosmeticPlugin` holds only what the server calls and hands it to `MCIdentityCosmeticLifecycle`. Put API in `MCIdentityCosmeticProvider`, never in the plugin class.
- Touch only `identity_equipped_cosmetics`, keyed by the player UUID. See [Storage Ownership](.agents/storage/storage-ownership.md) and [Cosmetic Data Model](.agents/storage/cosmetic-data-model.md).
- `api`, `common` and `tools` never import a platform type. See [Module Isolation](.agents/architecture/module-isolation.md).
- Nothing blocks a game or region thread. See [Threading and Async Work](.agents/threading/folia-threading-model.md).
- Never change `project-version` without the owner's approval. See [Repository Rules](.agents/architecture/repository-rules.md).
- Every change is written to the log of MCLibs: `CosmeticLogEntries` says what a call of `IMCIdentityCosmeticDB` changed. Give a new storage function that changes something a case there, with a test, and never log a secret, chat text, a place or an item.

## External Integrations

- MCLibs, hard dependency (0.15.0 or newer): scheduler, messages and the agent contract, never copied or shaded: [Decision 0005](.agents/decisions/0005-shared-code-from-mclibs-and-mcidentity.md).
- MCIdentity core, hard dependency (10.0.0 or newer): the loaded-player check and the storage helpers: [MCIdentity Integration](.agents/integrations/mcidentity-integration.md).
- MCAgents, MCMultiverse and MCRealm, soft dependencies: [Plugin Dependencies](.agents/integrations/hard-dependencies.md).

## Documentation

### Architecture and API

- [Repository Map](.agents/architecture/repository-map.md): classes, entry points, tests
- [Repository Rules](.agents/architecture/repository-rules.md): standing rules and conventions
- [Module Isolation](.agents/architecture/module-isolation.md): pure Java layers
- [Safe Degradation](.agents/architecture/safe-degradation.md): failure handling
- [Provider Contract](.agents/api/provider-contract.md): the API file and the published `api` module

### Storage

- [Storage Abstraction](.agents/storage/storage-abstraction.md): backends and contract rules
- [Storage Ownership](.agents/storage/storage-ownership.md): the one table this plugin owns
- [Cosmetic Data Model](.agents/storage/cosmetic-data-model.md): table and columns
- [Schema Migrations](.agents/storage/schema-migrations.md): idempotent schema rules
- [SQL Injection Prevention](.agents/storage/sql-injection-prevention.md): bound values only

### Integrations and Threading

- [MCIdentity Integration](.agents/integrations/mcidentity-integration.md): the loaded-player lookup
- [Plugin Dependencies](.agents/integrations/hard-dependencies.md): declared dependencies
- [Threading and Async Work](.agents/threading/folia-threading-model.md): scheduler abstraction

### Build, CI, Security and Wiki

- [Gradle Build Rules](.agents/build/gradle-multi-project-rules.md): modules, scoping, shading
- [Server Jar Export](.agents/build/server-jar-export.md): the distributed jar
- [Verification Gates](.agents/ci/ci-pipeline.md): workflows and local gates
- [Secret Management](.agents/security/secret-management.md): credentials
- [Documentation Placement](.agents/wiki/documentation-placement.md): which wiki page to update

## Skills

For changing this repository:

- [Add a Provider Function](.agents/skills/add-provider-function/SKILL.md): add one function to the API
- [Build and Test MCIdentityCosmetic](.agents/skills/build-and-test/SKILL.md): build, test, jar
- [Implement a Feature](.agents/skills/feature-implementation-steps/SKILL.md): layer by layer
- [Add a Cosmetic Field](.agents/skills/add-cosmetic-field/SKILL.md): extend the table
- [Add a Storage Backend](.agents/skills/add-storage-backend/SKILL.md): new database type
- [Publish a Release](.agents/skills/publish-release/SKILL.md): release branch and publishing
- [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md): keep these docs current

For using the plugin from another one (published, public contract only):

- [mcidentitycosmetic-read-cosmetics](skills/mcidentitycosmetic-read-cosmetics/SKILL.md): read what a player wears
- [mcidentitycosmetic-set-skin](skills/mcidentitycosmetic-set-skin/SKILL.md): set or clear a skin
- [mcidentitycosmetic-set-aura](skills/mcidentitycosmetic-set-aura/SKILL.md): set or clear an aura
- [mcidentitycosmetic-guard-cosmetic-change](skills/mcidentitycosmetic-guard-cosmetic-change/SKILL.md): refuse a change made by command
- [mcidentitycosmetic-draw-aura](skills/mcidentitycosmetic-draw-aura/SKILL.md): draw an aura

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known bugs and limitations
- [History Index](.agents/history/history-index.md): chronological record of changes
- [Decisions Index](.agents/decisions/decisions-index.md): significant technical decisions

## Working Rules

- Before starting a task, read Project Status and Open Work.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md).
