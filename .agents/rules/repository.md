---
name: repository-rules
description: Rules specific to the MCIdentityCosmetic add-on plugin repository.
---

# Repository-specific rules — mcidentity-cosmetic

This repository is the **MCIdentityCosmetic Minecraft plugin**: a Gradle multi-project
build (`api`, `common`, `bukkit`, `platforms:*`) that ships cosmetics across
SpigotMC, PaperMC, and Folia. It is an **add-on** to the core MCIdentity plugin,
not a fork of it. Read [`INDEX.md`](INDEX.md) for the module and package layout
before making changes.

## Rules

* **Own your tables, only your tables.** This plugin creates and owns `identity_equipped_cosmetics`.
  Never read or write a table belonging to the core plugin, the skill add-on, or
  any sibling. See
  [`../architecture/storage_ownership.md`](../architecture/storage_ownership.md).
* **Key by identity.** A cosmetic is the skin and aura equipped on an identity. Every row is keyed by an identity UUID, never
  a player UUID.
* **Module boundaries.** Keep `api` and `common` pure Java; confine platform
  types to `bukkit` and `platforms:*`. See
  [`../architecture/module_isolation.md`](../architecture/module_isolation.md).
* **Async + Folia.** Never block the game thread; route persistence through the
  async executor and world work through the `PlatformScheduler`. See
  [`../performance/async_first_policy.md`](../performance/async_first_policy.md).
* **Bottom-up changes.** Define contracts in `api` before implementing in
  `common`/`bukkit`. See
  [`../planning/feature_implementation_steps.md`](../planning/feature_implementation_steps.md).
* **Docs and index.** Keep the `wiki/` pages and `INDEX.md` current with any
  structural or user-facing change.
