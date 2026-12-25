---
name: Provider Contract
description: Design standards for MCIdentityCosmeticProvider, the one API file, and the published api module.
tags:
  - agents/domain
  - area/api
related:
  - "[[module-isolation]]"
  - "[[cosmetic-data-model]]"
source-paths:
  - api/
  - common/
updated: 2026-12-25
---

# Provider Contract

`common/.../MCIdentityCosmeticProvider` is the whole API. Other plugins load it from
Bukkit's services manager; `MCIdentityCosmeticLifecycle` registers it in `start` and
unregisters it in `stop` before storage stops. The `api` module
(`io.github.mcoriax:mcidentity-cosmetic-api`) holds the model and the storage contract.

## The API file

* Each function has at most one guard and one call, and returns. No loop, stream, cache,
  log or file access. `MCIdentityCosmeticProviderTest` reads the source and enforces it.
* The Javadoc there is the only description of a function.
* Functions: `getCosmetics`, `saveSkin`, `saveAura`. A null UUID throws
  `NullPointerException`, and a skin or aura that `CosmeticValues` refuses throws
  `IllegalArgumentException`.

## Standards

* **Pure Java.** No Bukkit, Folia or MCIdentity type crosses the `api` boundary
  ([[module-isolation]]).
* **Async.** Every function returns a `CompletableFuture`. `IMCIdentityCosmeticDB` declares
  the same three operations for the backends, with `initializeSchema` and `shutdown`.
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
