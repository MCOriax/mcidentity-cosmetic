---
name: feature-implementation-steps
description: Bottom-up procedure for implementing a feature in this repository — contract, persistence, schema, platform wiring, entry points, docs.
---

# Skill: Feature Implementation Steps

Work bottom-up so each layer is testable before the next depends on it.

1. **Contract (`api`).** Add or extend the pure model type or interface. No
   Bukkit or Folia imports.
2. **Persistence (`common`).** Extend the storage contract, then implement it in
   **every** backend in the same change — the three SQL dialects, MongoDB, and
   the central server client.
3. **Schema.** Add the DDL idempotently, and check
   [`../database/schema-migrations.md`](../database/schema-migrations.md) before
   changing an existing column.
4. **Platform wiring (`bukkit`).** GUI, listeners, commands, and events. Hop back
   onto the owning thread before touching a player.
5. **Entry points (`platforms:*`).** Only if the feature needs new registration
   or a new `plugin.yml` entry.
6. **Docs.** Update the page that covers the changed surface, per
   [`../rules/documentation-placement.md`](../rules/documentation-placement.md),
   and the index that owns any file you added or removed — both in the same
   commit as the change.

**Do not bump the version.** A release is its own task, and the version changes
only with explicit user approval — `agents://rules/versioning.md`.

## Before starting

* Confirm the feature belongs to this add-on and not to the core plugin. If it
  is about identity, stats, or sessions, it is not ours.
* Confirm it needs a new column before adding one; a config setting is often the
  right answer instead.
