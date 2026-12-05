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
updated: 2026-12-05
---

# Module Isolation

## Rule

* `api`, `common` and `tools` are **pure Java**. They never import a Bukkit, Paper, Spigot
  or Folia type, and `api` never names an MCIdentity type.
* Minecraft-specific code (GUI, listeners, commands, scheduling, the MCAgents bridge) lives
  in `bukkit` and the `platforms:*` entry points.

## Why

* The data layer and contracts stay unit-testable without a running server.
* The same core runs unchanged on SpigotMC, PaperMC and Folia.
* Platform quirks cannot leak into persistence or the public API.

## Enforcement

If core logic seems to need a Minecraft or MCIdentity type, invert the dependency: expose
a pure abstraction from `api` and implement it in `bukkit`. `ProfessionSource` (implemented
by `bukkit/identity/MCIdentityProfessionSource`) is the reference example. Threading
belongs to the scheduler abstraction in `bukkit`, not to `common`.
