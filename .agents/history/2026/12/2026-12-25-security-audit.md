---
name: Security Audit
description: Fixes from a security audit - checked skins and auras, failed saves that are reported, the menu found by its holder, and database TLS.
tags:
  - agents/history
date: 2026-12-25
---

# Security Audit

- Any text was stored as a skin or an aura. `CosmeticValues` accepts only a head texture on `textures.minecraft.net` and a short aura code. The provider throws `IllegalArgumentException`, and `/cosmetic` shows the reason.
- A failed write was logged and then shown as saved. Writes now fail their future; `MCIdentityCosmeticService` answers a `SaveResult`, and the player reads the failure.
- Two quick changes of one player could be stored in the wrong order. The service takes one change per player at a time. Direct writes of other plugins stay unordered, see the known issues.
- A chest named `Cosmetic GUI` was locked. The menu now has its own `CosmeticMenu` holder.
- MySQL ran without TLS, and no database call had a time limit. The addresses come from MCLibs, with the new key `ssl`; MongoDB has a 30 second read limit.
- Compiles against MCLibs 0.8.0, which a server now needs. It signs central requests with an issued key and refuses `http` to another machine.
- The MCLibs libraries are named `mclibs-*` from 0.8.0 on, because the owner renames the repository to `mclibs`.
