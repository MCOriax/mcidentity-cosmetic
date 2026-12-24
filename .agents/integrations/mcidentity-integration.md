---
name: MCIdentity Integration
description: What MCIdentityCosmetic reads from the core MCIdentity plugin, how the lookup is bound, and the core version it needs.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[hard-dependencies]]"
source-paths:
  - bukkit/
  - common/
  - gradle.properties
updated: 2026-12-24
---

# MCIdentity Integration

MCIdentity is the core plugin and a hard dependency (`depend` in
`plugin.yml`). It owns professions, stats and the worn profession. This add-on reads one
thing from it at runtime: which profession the player currently wears.

## The lookup

* `MCIdentityCosmeticService#wornProfession(UUID)` in `bukkit` calls the core's
  `MCIdentityProvider.getActiveProfession(UUID)`, loaded from the services manager, a RAM-only lookup, safe on any thread. No
  other class asks the core.
* Empty means "show nothing". `MCIdentityCosmeticService` refuses to read or save when the
  player wears no profession; it never falls back to another key.
* Never read or write MCIdentity's database, config or item formats. See
  [[storage-ownership]].

## Keyed by the player

Since MCIdentity 5.0.0 a player has one character, keyed by their own UUID, and wears one
profession at a time. Every row this plugin stores is keyed by the player UUID, so cosmetics follow the player whichever profession
they wear. The worn profession only gates whether the player may use cosmetics now.

## Compile-time artifacts

| Module | Artifact | Used |
|---|---|---|
| `common` | `io.github.mcoriax:mcidentity-common` | `DatabaseWorker`, `CentralStorageClient` |
| `bukkit` | `io.github.mcoriax:mcidentity-bukkit` | `MCIdentityProvider` (in `mcidentity-common`), `DatabaseOptions`, `StorageRetry` |

Both are `compileOnly` and never shaded, at the version in `mcidentity-core-version` in
`gradle.properties`. Version floor and enable checks: [[hard-dependencies]].
