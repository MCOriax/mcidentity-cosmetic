---
name: add-storage-backend
description: Add a new database type behind IMCIdentityCosmeticDB and make database.type select it. Use when a new persistence backend is required.
metadata:
  tags: agents/skill area/storage
  related: "storage-abstraction sql-injection-prevention"
  updated: "2026-12-24"
---

# Add a Storage Backend

Adds a backend that satisfies `api/db/IMCIdentityCosmeticDB` and is selectable through `database.type`.

## When to Use

- A new database type must store cosmetics.

## Steps

1. Implement `IMCIdentityCosmeticDB` in `common/db/`. For SQL, extend `AbstractSqlCosmeticDB` (or `AbstractServerSqlCosmeticDB` for a networked server), supply only the dialect statements, and run work on MCIdentity's `DatabaseWorker`.
2. Keep the failure rules: a failed read gives `Cosmetics.NONE`, a failed write is logged and completes, only `initializeSchema()` fails its future. `shutdown()` finishes queued writes first.
3. Create the schema idempotently with the shape of `CosmeticSchema`: `player_uuid`, `skin`, `aura`, `updated_at`. Bind every value.
4. Register the type in `common/MCIdentityCosmeticManager.createDatabase` and add its section to `platforms/engine/src/main/resources/config.yml`; MCIdentity's `DatabaseOptions` reads it by the type name.
5. A driver that MCLibs does not list yet goes into the `plugin.yml` of MCLibs (`MCEngine/plugin-libs`) first, and MCLibs is released. Then declare it `compileOnly` in `common/build.gradle`, at the version MCLibs lists. Never add a `libraries` block here and never shade a driver.
6. Test every operation. A driver that cannot run offline is covered over mocks.
7. Document it in `wiki/reference/database.md` and `wiki/environments/env.md`.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN` (read:packages), because MCLibs and MCIdentity come from GitHub Packages.
