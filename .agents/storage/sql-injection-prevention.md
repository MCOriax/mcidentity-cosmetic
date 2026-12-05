---
name: SQL Injection Prevention
description: How MCIdentityCosmetic keeps every query safe, with bound values and column names limited to the CosmeticSchema allow-list.
tags:
  - agents/domain
  - area/storage
related:
  - "[[storage-abstraction]]"
source-paths:
  - common/
updated: 2026-12-05
---

# SQL Injection Prevention

* **Every value is bound** with a `?` placeholder: player UUIDs, skins, aura codes and any
  config-supplied value.
* **Identifiers cannot be bound**, so a column name that reaches SQL comes only from the
  frozen `CosmeticSchema.COLUMNS` set (`skin`, `aura`). The upsert builds its column into
  the statement and is safe only because of that allow-list. Never widen it from a
  request, a config file or a player.
* Aura codes and skins supplied by players or admins are values, not identifiers.
* Never build a query by formatting a name the caller passed in.
