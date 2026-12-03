---
name: Agents Index
description: Index of MCIdentityCosmetic's local rules, architecture, knowledge, procedures and tool specs under .agents/.
---

# Agents Index

**Scope:** `.agents/` rule and knowledge folders
**Parent:** [root-index](root-index.md)

## Rules

| File | Purpose |
|---|---|
| [`../rules/repository.md`](../rules/repository.md) | The rules for every change, each linked to its owning file, plus repository conventions. |
| [`../rules/documentation-placement.md`](../rules/documentation-placement.md) | Which wiki page covers which surface, where config keys live, the website mirror. |

## Architecture

| File | Purpose |
|---|---|
| [`../architecture/storage-ownership.md`](../architecture/storage-ownership.md) | This plugin owns `identity_equipped_cosmetics` and touches nothing else. |
| [`../architecture/storage-abstraction.md`](../architecture/storage-abstraction.md) | Every backend behind `IMCIdentityCosmeticDB`, and how the SQL backends share code. |
| [`../architecture/module-isolation.md`](../architecture/module-isolation.md) | `api`, `common` and `tools` never import a platform type. |

## Knowledge

| File | Purpose |
|---|---|
| [`../knowledge/cosmetic-data-model.md`](../knowledge/cosmetic-data-model.md) | The table, the skin and aura columns, and player keying. |
| [`../knowledge/mcidentity-integration.md`](../knowledge/mcidentity-integration.md) | Reading the worn profession from the core plugin and the core artifacts compiled against. |
| [`../knowledge/folia-threading-model.md`](../knowledge/folia-threading-model.md) | Async database work, the `Schedulers` registry, and a Folia review checklist. |

## Database

| File | Purpose |
|---|---|
| [`../database/schema-migrations.md`](../database/schema-migrations.md) | Idempotent schema creation and compatible evolution. |
| [`../database/sql-injection-prevention.md`](../database/sql-injection-prevention.md) | Bound values and the `CosmeticSchema.COLUMNS` allow-list. |

## API

| File | Purpose |
|---|---|
| [`../api/provider-contract.md`](../api/provider-contract.md) | Design standards for the published contracts. |

## Dependencies

| File | Purpose |
|---|---|
| [`../dependencies/hard-dependencies.md`](../dependencies/hard-dependencies.md) | MCIdentity as the hard dependency, its minimum version, and the soft dependencies. |
| [`../dependencies/gradle-multi-project-rules.md`](../dependencies/gradle-multi-project-rules.md) | Modules, build logic, repositories, scopes and shading. |

## Deploy

| File | Purpose |
|---|---|
| [`../deploy/github-packages-publishing.md`](../deploy/github-packages-publishing.md) | The published libraries, their coordinates, and the publish workflow. |
| [`../deploy/engine-jar-export.md`](../deploy/engine-jar-export.md) | Export the universal jar to a test server and check it. |

## Workflows

| File | Purpose |
|---|---|
| [`../workflows/ci-pipeline.md`](../workflows/ci-pipeline.md) | Local verification gates and what the GitHub workflows run. |

## Ethics

| File | Purpose |
|---|---|
| [`../ethics/safe-degradation.md`](../ethics/safe-degradation.md) | Reads and writes fail soft, schema setup fails loud, never show the wrong data. |

## Security

| File | Purpose |
|---|---|
| [`../security/secret-management.md`](../security/secret-management.md) | Credentials from config and environment only, never logged. |

## Skills

| File | Purpose |
|---|---|
| [`../skills/features/feature-implementation-steps.md`](../skills/features/feature-implementation-steps.md) | Bottom-up order for a feature across the modules. |
| [`../skills/storage/add-storage-backend.md`](../skills/storage/add-storage-backend.md) | Add a new `database.type` backend. |
| [`../skills/schema/add-cosmetic-field.md`](../skills/schema/add-cosmetic-field.md) | Add a column to the cosmetic table compatibly. |

## Tools

| File | Purpose |
|---|---|
| [`../tools/schema-parity-validator.json`](../tools/schema-parity-validator.json) | Checks that every backend implements the same schema and operations. |
