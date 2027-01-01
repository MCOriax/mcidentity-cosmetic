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
updated: 2027-01-01
---

# MCIdentity Integration

MCIdentity is the core plugin and a hard dependency (`depend` in
`plugin.yml`). It owns the identity and its stats. This add-on reads one
thing from it at runtime: whether the player is loaded.

## The lookup

* `MCIdentityCosmeticService#isLoaded(UUID)` in `bukkit` calls the core's
  `MCIdentityProvider.getSession(UUID)`, loaded from the services manager, a RAM-only lookup, safe on any thread. No
  other class asks the core.
* No session means "show nothing". `MCIdentityCosmeticService` refuses to read or save then.
* Never read or write MCIdentity's database, config or item formats. See
  [[storage-ownership]].

## Keyed by the player

Every row this plugin stores is keyed by the player UUID. MCIdentityProfessions is not needed.

## Compile-time artifacts

| Module | Artifact | Used |
|---|---|---|
| `common` | `io.github.mcoriax:mcidentity-common` | `DatabaseWorker`, `CentralStorageClient` |
| `bukkit` | `io.github.mcoriax:mcidentity-bukkit` | `MCIdentityProvider` (in `mcidentity-common`), `DatabaseOptions`, `StorageRetry` |

Both are `compileOnly` and never shaded, at the version in `mcidentity-core-version` in
`gradle.properties`. Version floor and enable checks: [[hard-dependencies]].
