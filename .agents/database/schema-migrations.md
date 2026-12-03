---
name: Schema Migrations
description: How the identity_equipped_cosmetics schema is created on every start and how it may evolve without losing data.
---

# Schema Migrations

* The schema is created on first start and re-run on every start, from
  `CosmeticSchema.CREATE_TABLE` (`CREATE TABLE IF NOT EXISTS`). Every statement must be
  idempotent so a restart is never destructive.
* A new column is added to every backend in the same change: SQLite, MySQL, PostgreSQL,
  the MongoDB document shape and the central server contract. The procedure is
  [`../skills/schema/add-cosmetic-field.md`](../skills/schema/add-cosmetic-field.md).
* Never drop or rename a column an older release wrote. Add a new one and leave the old in
  place unless the owner explicitly asks for the destructive change; such a release states
  in its notes what is lost.
* Never issue DDL against a table this plugin does not own
  ([`../architecture/storage-ownership.md`](../architecture/storage-ownership.md)).
