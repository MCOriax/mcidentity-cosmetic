---
name: agents-index
description: Index of the MCIdentityCosmetic instruction set — this repository's own rules, skills, personas, and domain constraints.
---

# Agents Index

**Scope:** `.agents/` instruction folders
**Parent:** [root-index](root-index.md)

This repository's own instructions only. Branching, commits, pull requests, the
task workflow, placement, versioning, and the creators are served by the
`lxagents-agents-base` connector — route to them through
`agents://index/root-index.md`, never from here. Any file added to or removed
from these folders is reflected here in the same commit.

## Rules

| File | Purpose |
|---|---|
| [`../rules/repository.md`](../rules/repository.md) | Rules specific to this repository — own your tables, key by identity, module boundaries. |
| [`../rules/documentation-placement.md`](../rules/documentation-placement.md) | Which wiki page covers which surface, where config keys live, what mirrors to the website. |

## Architecture

| File | Purpose |
|---|---|
| [`../architecture/storage-ownership.md`](../architecture/storage-ownership.md) | This plugin owns `identity_equipped_cosmetics` and touches nothing else. |
| [`../architecture/storage-abstraction.md`](../architecture/storage-abstraction.md) | Keep every backend behind one persistence facade. |
| [`../architecture/module-isolation.md`](../architecture/module-isolation.md) | `api`/`common` must never import a platform type. |

## Knowledge

| File | Purpose |
|---|---|
| [`../knowledge/cosmetic-data-model.md`](../knowledge/cosmetic-data-model.md) | The skin and aura columns, their formats, and identity scoping. |
| [`../knowledge/mcidentity-integration.md`](../knowledge/mcidentity-integration.md) | Reading the player's active identity from the core plugin. |
| [`../knowledge/folia-threading-model.md`](../knowledge/folia-threading-model.md) | Folia regions and the `PlatformScheduler` abstraction. |

## Skills

| File | Purpose |
|---|---|
| [`../skills/feature-implementation-steps.md`](../skills/feature-implementation-steps.md) | Bottom-up order for implementing a feature across the modules. |
| [`../skills/add-storage-backend.md`](../skills/add-storage-backend.md) | Implement a new storage backend. |
| [`../skills/add-cosmetic-field.md`](../skills/add-cosmetic-field.md) | Add a field to the cosmetic schema compatibly. |

## Database

| File | Purpose |
|---|---|
| [`../database/schema-migrations.md`](../database/schema-migrations.md) | Idempotent schema creation and compatible evolution. |
| [`../database/sql-injection-prevention.md`](../database/sql-injection-prevention.md) | Bound parameters and identifier allow-lists. |

## Performance

| File | Purpose |
|---|---|
| [`../performance/async-first-policy.md`](../performance/async-first-policy.md) | Never issue a database call on a game thread. |
| [`../performance/ram-caching-rules.md`](../performance/ram-caching-rules.md) | Cache by identity, drop on swap and disconnect. |

## API

| File | Purpose |
|---|---|
| [`../api/provider-contract.md`](../api/provider-contract.md) | Design standards for the published contracts. |

## Security

| File | Purpose |
|---|---|
| [`../security/secret-management.md`](../security/secret-management.md) | Credentials from config and environment only, never logged. |
| [`../security/dependency-supply-chain.md`](../security/dependency-supply-chain.md) | Dependency sourcing and shaded-jar integrity. |

## Dependencies

| File | Purpose |
|---|---|
| [`../dependencies/hard-dependencies.md`](../dependencies/hard-dependencies.md) | The MCIdentity hard dependency and its minimum version. |
| [`../dependencies/gradle-multi-project-rules.md`](../dependencies/gradle-multi-project-rules.md) | `compileOnly` scoping and shading rules. |
| [`../dependencies/java-25-toolchain.md`](../dependencies/java-25-toolchain.md) | Java 25 features and the Foojay toolchain. |

## Deploy

| File | Purpose |
|---|---|
| [`../deploy/github-packages-publishing.md`](../deploy/github-packages-publishing.md) | Publish the library jars to the GitHub Maven registry. |
| [`../deploy/engine-jar-export.md`](../deploy/engine-jar-export.md) | Export the shaded universal jar to a test server. |

## Workflows

| File | Purpose |
|---|---|
| [`../workflows/ci-pipeline.md`](../workflows/ci-pipeline.md) | Build, test, dialect parity, shading, and documentation gates. |

## Personas

| File | Purpose |
|---|---|
| [`../personas/mc-plugin-architect.md`](../personas/mc-plugin-architect.md) | Senior cross-platform Minecraft plugin developer persona. |
| [`../personas/database-specialist.md`](../personas/database-specialist.md) | DBA persona for dialect-agnostic, injection-safe queries. |

## Ethics

| File | Purpose |
|---|---|
| [`../ethics/safe-degradation.md`](../ethics/safe-degradation.md) | Reads and writes fail soft; schema setup fails loud; never show the wrong identity's data. |

## Compliance

| File | Purpose |
|---|---|
| [`../compliance/license-headers.md`](../compliance/license-headers.md) | License headers and no source copying between repositories. |

## Tools

| File | Purpose |
|---|---|
| [`../tools/schema-parity-validator.json`](../tools/schema-parity-validator.json) | Validate every backend implements the same schema and operations. |
| [`../tools/identity-scope-linter.json`](../tools/identity-scope-linter.json) | Catch persistence keyed by player instead of identity. |
