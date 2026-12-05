---
name: 0002 Own Only the Equipped Cosmetics Table
description: The plugin creates and touches only identity_equipped_cosmetics and never another plugin's table.
tags:
  - agents/decision
  - area/storage
date: 2026-08-29
status: accepted
related:
  - "[[storage-ownership]]"
  - "[[cosmetic-data-model]]"
---

# 0002 Own Only the Equipped Cosmetics Table

## Context

The MCIdentity ecosystem is a core plugin plus add-ons, and each must be installable and removable on its own.

## Decision

This plugin creates, migrates, reads and writes only `identity_equipped_cosmetics`. It never joins onto or declares a foreign key to a core table, and reads only the worn profession from the core, from memory.

## Consequences

- The core schema can change without breaking this add-on.
- Dropping this plugin's table never corrupts core data.

## Evidence

- [[storage-ownership]]
- `common/src/main/java/io/github/mcoriax/mcidentitycosmetic/common/db/CosmeticSchema.java`
