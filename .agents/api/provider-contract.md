---
name: Provider Contract
description: Design standards for the published MCIdentityCosmetic api module, CosmeticProvider and IMCIdentityCosmeticDB.
---

# Provider Contract

The `api` module is what integrating plugins compile against
(`io.github.mcoriax:mcidentity-cosmetic-api`). Treat it as a published surface.

## Standards

* **Pure Java.** No Bukkit, Folia or MCIdentity type crosses this boundary
  ([`../architecture/module-isolation.md`](../architecture/module-isolation.md)).
* **Async.** `CosmeticProvider` and `IMCIdentityCosmeticDB` return a `CompletableFuture`
  for every operation (`getCosmetics`, `saveSkin`, `saveAura`, and `initializeSchema` on
  the database).
* **Player-keyed.** Every method takes the player's own UUID
  ([`../knowledge/cosmetic-data-model.md`](../knowledge/cosmetic-data-model.md)).
* **No null result.** A player with nothing saved gets `Cosmetics.NONE` (both fields
  null), never a null `Cosmetics`.

## Compatibility

* Adding an abstract method to a published interface breaks implementors. Prefer a default
  method or a new interface.
* Renaming a record component (`Cosmetics`, `ActiveProfession`) changes its accessor and
  breaks callers.
* A change here updates [`../../wiki/reference/api.md`](../../wiki/reference/api.md) in the
  same commit.
