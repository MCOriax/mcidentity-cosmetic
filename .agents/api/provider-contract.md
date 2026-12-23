---
name: Provider Contract
description: Design standards for the published MCIdentityCosmetic api module, CosmeticProvider and IMCIdentityCosmeticDB.
tags:
  - agents/domain
  - area/api
related:
  - "[[module-isolation]]"
  - "[[cosmetic-data-model]]"
source-paths:
  - api/
updated: 2026-12-22
---

# Provider Contract

The `api` module is what integrating plugins compile against
(`io.github.mcoriax:mcidentity-cosmetic-api`). Treat it as a published surface.

## Standards

* **Pure Java.** No Bukkit, Folia or MCIdentity type crosses this boundary
  ([[module-isolation]]).
* **Async.** `CosmeticProvider` returns a `CompletableFuture` for every operation
  (`getCosmetics`, `saveSkin`, `saveAura`). `IMCIdentityCosmeticDB` extends it for the
  storage backends with `initializeSchema` and `shutdown`.
* **One write per field.** There is no combined save, so saving a skin cannot clear an aura.
* **Player-keyed.** Every method takes the player's own UUID
  ([[cosmetic-data-model]]).
* **No null result.** A player with nothing saved gets `Cosmetics.NONE` (both fields
  null), never a null `Cosmetics`.

## Compatibility

* Adding an abstract method to a published interface breaks implementors. Prefer a default
  method or a new interface.
* Renaming a record component (`Cosmetics`) changes its accessor and
  breaks callers.
* A change here updates `wiki/reference/api.md` in the
  same commit.
