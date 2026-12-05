---
name: Add a Cosmetic Field
description: Add a column or document field for a new cosmetic to every storage backend without breaking existing rows. Use when a new cosmetic kind must be stored.
tags:
  - agents/skill
  - area/storage
related:
  - "[[cosmetic-data-model]]"
  - "[[schema-migrations]]"
  - "[[provider-contract]]"
updated: 2026-12-05
---

# Add a Cosmetic Field

Adds a stored cosmetic value to the `identity_equipped_cosmetics` table and every backend in one change.

## When to Use

- A new cosmetic kind, besides `skin` and `aura`, must be persisted.

## Prerequisites

- Read [[cosmetic-data-model]] and [[schema-migrations]].

## Steps

1. Justify the field. It must describe a cosmetic. Anything about the character or profession belongs to the core plugin.
2. Make it nullable with a sensible default, because rows written by earlier versions do not have it.
3. Add it to `CosmeticSchema` (the `CREATE_TABLE` statement and, if it is upserted by name, `COLUMNS`). Then add it to every backend in one change: the three SQL dialects, the MongoDB document shape and the central server client.
4. Extend the model `api/model/Cosmetics`. A record component rename breaks integrators ([[provider-contract]]).
5. Test the round trip by extending `SQLiteCosmeticRoundTripTest`, plus the absent-value fallback and a malformed value.
6. Document it in `wiki/reference/database.md` and [[cosmetic-data-model]].

## Verification

```bash
./gradlew :common:test
```

## Troubleshooting

> [!warning] Never rename or repurpose an existing column
> Never add a `NOT NULL` column without a default.

## Related

- [[add-storage-backend|Add a Storage Backend]]
