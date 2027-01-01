---
name: add-cosmetic-field
description: Add a column or document field for a new cosmetic to every storage backend without breaking existing rows. Use when a new cosmetic kind must be stored.
metadata:
  tags: agents/skill area/storage
  related: "cosmetic-data-model schema-migrations"
  updated: "2026-12-24"
---

# Add a Cosmetic Field

Adds a stored cosmetic value to the `identity_equipped_cosmetics` table (one row per player UUID, columns `skin TEXT`, `aura VARCHAR(255)`, `updated_at`) in every backend.

## When to Use

- A new cosmetic kind, besides `skin` and `aura`, must be persisted.

## Steps

1. Justify the field. It must describe a cosmetic. Anything about the character belongs to MCIdentity, and about a profession to MCIdentityProfessions.
2. Make it nullable: rows written by earlier versions do not have it. Never drop, rename or repurpose a column, never add `NOT NULL` without a default, and never touch another plugin's table.
3. In `common/db/CosmeticSchema`, add it to `CREATE_TABLE` (idempotent, `CREATE TABLE IF NOT EXISTS`) and to `COLUMNS`, the only identifiers that may reach SQL. Every value stays a bound parameter. Existing tables need an idempotent `ALTER TABLE` from `schemaStatements()` with `isIgnorableSchemaError`.
4. Change every backend in one go: `AbstractSqlCosmeticDB` and its dialects, the `MongoDB` document and `common/central/MCIdentityCosmeticCentralServer`.
5. Extend the record `api/model/Cosmetics`. Its components are a public contract.
6. Add the read and write to `MCIdentityCosmeticProvider` (one call each) and `IMCIdentityCosmeticDB`, then update `skills/`.
7. Extend `SQLiteCosmeticRoundTripTest`, including an absent and a blank value.
8. Update `wiki/reference/database.md` and `wiki/reference/api.md`.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN` (read:packages), because MCLibs and MCIdentity come from GitHub Packages.

## Related

- [Add a Provider Function](../add-provider-function/SKILL.md)
