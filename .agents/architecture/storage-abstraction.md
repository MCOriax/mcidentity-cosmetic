---
name: Storage Abstraction
description: How every MCIdentityCosmetic storage backend sits behind the one IMCIdentityCosmeticDB contract and how the SQL backends share code.
---

# Storage Abstraction

All persistence goes through `api/db/IMCIdentityCosmeticDB`. Callers (the GUI, the
command, the listeners, the AI tool port) never see which backend is configured.

## Backends

`database.type` in `config.yml` selects one, through
`MCIdentityCosmeticManager.createDatabase` in `common` and `bukkit/storage/CosmeticStorage`
(creation and schema retry):

| Type | Class |
|---|---|
| `sqlite` (default) | `common/db/SQLiteDB` |
| `mysql` | `common/db/MySQLDB` |
| `postgresql` | `common/db/PostgreSQLDB` |
| `mongodb` | `common/db/MongoDB` |
| `central` | `common/central/MCIdentityCosmeticCentralServer`, over the core's `CentralHttpClient` |

## Rules

* The three SQL backends share their query logic in `AbstractSqlCosmeticDB` (MySQL and
  PostgreSQL through `AbstractServerSqlCosmeticDB`). A subclass supplies only its
  connection and the statements whose syntax differs (DDL, insert-ignore, upserts).
* Table and column names come from `CosmeticSchema`; every value is a bound parameter. See
  [`../database/sql-injection-prevention.md`](../database/sql-injection-prevention.md).
* Every backend runs on `DatabaseExecutor`, which also owns the failure semantics described
  in [`../ethics/safe-degradation.md`](../ethics/safe-degradation.md).
* Never leak a JDBC or Mongo type out of the storage package, and never widen the contract
  for one backend's convenience.
* A contract change lands in every backend, including the central server client, in the
  same change. [`../tools/schema-parity-validator.json`](../tools/schema-parity-validator.json)
  lists the parity checks.
