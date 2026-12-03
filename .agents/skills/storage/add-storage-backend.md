---
name: Add a Storage Backend
description: Steps for adding a new database.type backend behind IMCIdentityCosmeticDB.
---

# Add a Storage Backend

1. **Implement `IMCIdentityCosmeticDB`** in `common/db/`. For SQL, extend
   `AbstractSqlCosmeticDB` (or `AbstractServerSqlCosmeticDB` for a networked server) and
   supply only the dialect-specific statements; run work on `DatabaseExecutor`.
2. **Create the schema** idempotently with the same shape `CosmeticSchema` defines.
3. **Register the type** in `MCIdentityCosmeticManager.createDatabase` so `database.type`
   selects it, and add its section to `config.yml` with options read through
   `bukkit/config/DatabaseOptions`.
4. **Declare the driver** `compileOnly` and list it under `libraries` in `plugin.yml` so
   the server downloads it.
5. **Test** every operation; a driver that cannot run in CI is covered over mocks.
6. **Document** it in [`../../wiki/reference/database.md`](../../../wiki/reference/database.md)
   and [`../../wiki/environments/env.md`](../../../wiki/environments/env.md).

The contract and failure rules it must meet are in
[`../architecture/storage-abstraction.md`](../../architecture/storage-abstraction.md).
