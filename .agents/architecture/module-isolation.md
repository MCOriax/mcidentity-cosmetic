---
name: Module Isolation
description: Which MCIdentityCosmetic modules must stay pure Java and where platform types are allowed.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[provider-contract]]"
source-paths:
  - api/
  - common/
  - tools/
  - bukkit/
updated: 2026-12-22
---

# Module Isolation

## Rule

* `api`, `common` and `tools` are **pure Java**. They never import a Bukkit, Paper, Spigot
  or Folia type. `api` names no MCIdentity or MCLibs type either; `common` uses the pure
  Java storage helpers of `mcidentity-common`, and `tools` the MCLibs agent contract.
* Minecraft-specific code (GUI, listeners, commands, scheduling, the MCAgents bridge) lives
  in `bukkit`. `platforms:engine` holds resources only.

## Why

* The data layer and contracts stay unit-testable without a running server.
* The same core runs unchanged on SpigotMC, PaperMC and Folia.
* Platform quirks cannot leak into persistence or the public API.

## Enforcement

If core logic seems to need a Minecraft type, invert the dependency: declare a small pure
interface next to the code that needs it and implement it in `bukkit`. `CosmeticToolPort`
in `tools` (implemented by `bukkit/bridge/mcagents/BukkitCosmeticToolPort`) is the
reference example. Hopping to a player's thread belongs to `bukkit`, not to `common`.
