---
name: Cosmetic Data Model
description: The identity_equipped_cosmetics table, its skin and aura columns, and the rules for reading and writing them.
tags:
  - agents/domain
  - area/storage
related:
  - "[[mcidentity-integration]]"
  - "[[schema-migrations]]"
source-paths:
  - common/
updated: 2026-12-25
---

# Cosmetic Data Model

One table, owned by this plugin and nothing else. Its name and statements live once in
`common/db/CosmeticSchema`.

## `identity_equipped_cosmetics`

| Column | Type | Meaning |
|---|---|---|
| `player_uuid` | `VARCHAR(36)`, primary key | The player's own UUID. |
| `skin` | `TEXT`, nullable | Base64 profile-property head texture the player wears. |
| `aura` | `VARCHAR(255)`, nullable | System code of the aura the player wears. |
| `updated_at` | `TIMESTAMP`, defaults to now | When the row was created. No write changes it and nothing reads it. |

MongoDB stores `skin` and `aura` in a collection of the same name, with the UUID as `_id` and no
`updated_at`.

## Rules

* **Keyed by the player.** The worn profession never changes which row is read; see
  [[mcidentity-integration]].
* **The two columns are independent.** Saving a skin never clears an aura, and the other
  way round. Each write upserts exactly one column, named from `CosmeticSchema.COLUMNS`.
* **Absent means "none".** A missing row or a null column is the normal state for a fresh
  player; render the default.
* **The skin is a long Base64 blob.** Keep it in a `TEXT` column and never log it in full.
* **Values are checked once, in `CosmeticValues`.** A skin names a texture on
  `textures.minecraft.net`. An aura is at most 255 letters, digits, `_`, `.`, `:` or `-`.
* **One change per player at a time.** `MCIdentityCosmeticService` answers `CHANGE_PENDING`
  until the first change is stored, so two changes keep their order.
