---
name: Threading and Async Work
description: How MCIdentityCosmetic keeps database work off game threads and hops back to the owning region thread through the MCLibs scheduler.
tags:
  - agents/domain
  - area/threading
related:
  - "[[safe-degradation]]"
source-paths:
  - bukkit/
  - common/
  - platforms/
updated: 2026-12-22
---

# Threading and Async Work

Folia partitions the world into regions, each ticked by its own thread. There is no single
main thread, so every rule below is written for Folia and holds on Spigot and Paper too.

## Database work

* Every database call runs on the backend's own worker pool (the core's `DatabaseWorker`).
  Never issue one from a listener, a command or a GUI click handler directly.
* Never `join()` or `get()` a future on a game or region thread. Chain a callback.
* A result that touches a player, an inventory or the world hops back with
  `PlatformScheduler#runForEntity(player, ...)` first.
  `MCIdentityCosmeticService.withActiveCosmetics` is the reference pattern.
* Never hold a lock across a database call, and never query inside a per-tick task or a
  movement handler.

## The scheduler abstraction

* `bukkit` compiles against plain `spigot-api` and cannot reference Folia types, so it
  schedules through the MCLibs `PlatformScheduler`.
* `MCIdentityCosmeticLifecycle` creates one with `PlatformSchedulers.create(plugin)`, which picks
  the Folia or the Bukkit one, and hands it to every class that schedules. Its tasks belong
  to this plugin and are cancelled with it.
* A task for a player who has left does not run, on every server type.

## Review checklist for a change touching storage, a GUI or scheduling

1. Does it issue a database call off the backend's worker pool?
2. Does a database callback touch a `Player`, an `Inventory` or the world without
   `runForEntity`?
3. Does anything block on a future from a listener, command or click handler?
4. Does anything call `Bukkit.getScheduler()` directly instead of the `PlatformScheduler`?
