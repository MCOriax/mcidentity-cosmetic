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
updated: 2026-12-05
---

# MCIdentity Integration

MCIdentity is the core plugin and a hard dependency (`depend: [MCIdentity]` in every
`plugin.yml`). It owns professions, stats and the worn profession. This add-on reads one
thing from it at runtime: which profession the player currently wears.

## The lookup

* `api/ProfessionSource#activeProfession(UUID)` is the pure-Java contract. `common` and
  `api` never name an MCIdentity type.
* `bukkit/identity/MCIdentityProfessionSource` binds it to the core's
  `IdentityProvider#getActiveProfession(UUID)`, a RAM-only lookup, resolved reflectively
  through the MCIdentity plugin's own classloader once at enable time.
* Empty means "show nothing". `MCIdentityCosmeticService` refuses to read or save when the
  player wears no profession; it never falls back to another key.
* Never read or write MCIdentity's database, config or item formats. See
  [[storage-ownership]].

## Keyed by the player

Since MCIdentity 5.0.0 a player has one character, keyed by their own UUID, and wears one
profession at a time. Every row this plugin stores is keyed by the player UUID
(`ActiveProfession.playerUuid()`), so cosmetics follow the player whichever profession
they wear. The worn profession only gates whether the player may use cosmetics now.

## Compile-time artifacts

`common` compiles against `io.github.mcoriax:mcidentity-common` (for `CentralHttpClient`,
used by the central backend) and `bukkit` and the platform modules against
`io.github.mcoriax:mcidentity-bukkit` (the scheduler types). Both are `compileOnly`,
`transitive = false`, never shaded, at the version in `mcidentity-core-version` in
`gradle.properties`. Version floor and enable checks:
[[hard-dependencies]].
