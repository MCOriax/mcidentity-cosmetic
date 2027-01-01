---
name: Storage Ownership
description: MCIdentityCosmetic owns the identity_equipped_cosmetics table and touches no table owned by another plugin.
tags:
  - agents/domain
  - area/storage
related:
  - "[[storage-abstraction]]"
  - "[[schema-migrations]]"
source-paths:
  - common/
updated: 2026-12-05
---

# Storage Ownership

This plugin creates, migrates, reads and writes **`identity_equipped_cosmetics`**. It
touches no other table, in no other schema, owned by no other plugin.

## Why

The MCIdentity ecosystem is a core plugin plus add-ons, and that split is only real if
each plugin owns its own data:

* A shared table would tie the core's and this add-on's release cycles together.
* The core's schema can change without warning; reading it would break this add-on on
  someone else's upgrade.
* An add-on that can be uninstalled cleanly must have data that can be dropped cleanly.

## Enforcement

* No SQL in this repository names a table other than `identity_equipped_cosmetics`.
* Never `JOIN` onto a core table such as `identity_keys` or `identity_properties`, and
  never declare a foreign key onto one. Store the player UUID as an opaque key.
* Dropping this plugin's table must never orphan or corrupt core data.
* The only thing read from the core is whether the player is loaded, an in-memory lookup, never a
  database read: [[mcidentity-integration]].
