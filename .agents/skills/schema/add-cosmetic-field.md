---
name: Add a Cosmetic Field
description: Steps for adding a column to identity_equipped_cosmetics without breaking rows that live servers already hold.
---

# Add a Cosmetic Field

1. **Justify it.** The field must describe a cosmetic. Anything about the character or
   profession belongs to the core plugin.
2. **Make it nullable** with a sensible default. Rows written by earlier versions do not
   have it.
3. **Add it to `CosmeticSchema`** (the `CREATE_TABLE` statement and, if it is upserted by
   name, `COLUMNS`), then to every backend in one change: the three SQL dialects, the
   MongoDB document shape and the central server client. Rules:
   [`../database/schema-migrations.md`](../../database/schema-migrations.md).
4. **Extend the model** `api/model/Cosmetics`, remembering that a record component rename
   breaks integrators ([`../api/provider-contract.md`](../../api/provider-contract.md)).
5. **Test** the round trip (extend `SQLiteCosmeticRoundTripTest`), the absent-value
   fallback and a malformed value.
6. **Document** it in [`../../wiki/reference/database.md`](../../../wiki/reference/database.md)
   and [`../knowledge/cosmetic-data-model.md`](../../knowledge/cosmetic-data-model.md).

Never rename or repurpose an existing column, and never add a `NOT NULL` column without a
default.
