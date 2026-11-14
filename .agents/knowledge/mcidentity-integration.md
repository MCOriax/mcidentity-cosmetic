---
name: mcidentity-integration
description: How this add-on reads the player's active identity from the core MCIdentity plugin.
---

# Knowledge: MCIdentity Integration

MCIdentity is a **hard dependency**. It owns professions, stats, and the worn
profession. This add-on reads exactly one thing from it: which profession the
player is currently wearing.

## The contract

* MCIdentity exposes `IdentityProvider#getActiveProfession(UUID)`, a RAM-only
  lookup. That single call is the entire integration surface.
* Never read MCIdentity's database, its config, or its item formats, and never
  write to any of them. See
  [`../architecture/storage-ownership.md`](../architecture/storage-ownership.md).

## The binding

* `common` depends on a pure interface, never on a MCIdentity type, so the
  logic stays testable without the core plugin present.
* `bukkit` binds that interface to the live plugin at enable time and resolves
  the provider reflectively through the MCIdentity plugin's own classloader.
  This keeps the build free of a credentialed GitHub Packages dependency and
  keeps a core version bump from breaking this jar at compile time.
* Resolve once at enable, cache the handle, and treat any resolution failure as
  "no worn profession", which shows nothing.

## Keyed by the player

Since MCIdentity 5.0.0 a player has one character, keyed by their own UUID, and
wears one profession at a time. Every row this plugin stores is keyed by the
**player** UUID, so cosmetics follow the player whichever profession they wear.
