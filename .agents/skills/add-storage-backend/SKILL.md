---
name: add-storage-backend
description: Add a new database type behind IMCIdentityCosmeticDB and make database.type select it. Use when a new persistence backend is required.
metadata:
  tags: agents/skill area/storage
  related: "storage-abstraction sql-injection-prevention"
  updated: "2026-12-22"
---

# Add a Storage Backend

Adds a backend that satisfies the persistence contract and is selectable through `database.type`.

## When to Use

- A new database type must store cosmetics.

## Prerequisites

- Read [[storage-abstraction]] for the contract and failure rules.

## Steps

1. Implement `IMCIdentityCosmeticDB` in `common/db/`. For SQL, extend `AbstractSqlCosmeticDB` (or `AbstractServerSqlCosmeticDB` for a networked server), supply only the dialect-specific statements, and run work on the core's `DatabaseWorker`.
2. Create the schema idempotently with the same shape `CosmeticSchema` defines ([[schema-migrations]]).
3. Register the type in `MCIdentityCosmeticManager.createDatabase` so `database.type` selects it. Add its section to `config.yml` ; the core's `DatabaseOptions` reads it by the type's name.
4. Declare the driver `compileOnly` and list it under `libraries` in `plugin.yml` so the server downloads it.
5. Test every operation. A driver that cannot run in CI is covered over mocks.
6. Document it in `wiki/reference/database.md` and `wiki/environments/env.md`.

## Verification

```bash
./gradlew :common:test
```

## Related

- [Add a Cosmetic Field](../add-cosmetic-field/SKILL.md)
