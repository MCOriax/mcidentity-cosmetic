---
name: Threading and Async Work
description: How MCIdentityCosmetic keeps database work off game threads and hops back to the owning region thread through its own Schedulers registry.
tags:
  - agents/domain
  - area/threading
related:
  - "[[safe-degradation]]"
source-paths:
  - bukkit/
  - common/
  - platforms/
updated: 2026-12-05
---

# Threading and Async Work

Folia partitions the world into regions, each ticked by its own thread. There is no single
main thread, so every rule below is written for Folia and holds on Spigot and Paper too.

## Database work

* Every database call runs on the backend's own executor (`common/db/DatabaseExecutor`).
  Never issue one from a listener, a command or a GUI click handler directly.
* Never `join()` or `get()` a future on a game or region thread. Chain a callback.
* A result that touches a player, an inventory or the world hops back with
  `Schedulers.runForEntity(player, ...)` first.
  `MCIdentityCosmeticService.withActiveCosmetics` is the reference pattern.
* Repeating background work uses `Schedulers.runAsyncAtFixedRate`.
* Never hold a lock across a database call, and never query inside a per-tick task or a
  movement handler.

## The scheduler abstraction

* `bukkit` compiles against plain `spigot-api` and cannot reference Folia types, so it
  schedules through `PlatformScheduler`.
* `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` come from the core
  plugin's `mcidentity-bukkit` artifact (`compileOnly`, provided at runtime).
  `platforms:foliamc` supplies `FoliaPlatformScheduler`; Spigot and Paper share the core's
  `BukkitPlatformScheduler`. `platforms:engine` (`EngineSchedulers`) detects the server at
  enable time and installs the right one.
* `bukkit/scheduler/Schedulers` is this plugin's own registry, bound to its own `Plugin`
  instance so tasks are cancelled with this plugin. Never schedule through the core
  plugin's `Schedulers`. `SharedSchedulerTest` covers this.

## Review checklist for a change touching storage, a GUI or scheduling

1. Does it issue a database call off the plugin's executor?
2. Does a database callback touch a `Player`, an `Inventory` or the world without
   `Schedulers.runForEntity`?
3. Does anything block on a future from a listener, command or click handler?
4. Does anything call `Bukkit.getScheduler()` directly instead of `Schedulers`?
