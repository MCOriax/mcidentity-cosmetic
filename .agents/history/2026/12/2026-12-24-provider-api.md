---
name: Provider API
description: MCIdentityCosmeticProvider became the one API file, and the plugin moved to MCIdentity 7.0.0.
tags:
  - agents/history
date: 2026-12-24
status: completed
---

# Provider API

## Changes

- `MCIdentityCosmeticProvider` is the whole API, registered with Bukkit's services manager.
- **Breaking:** `CosmeticProvider` and `MCIdentityCosmeticProvider.instance` are removed,
  and `IMCIdentityCosmeticDB` no longer extends an interface.
- **Breaking:** MCIdentity 7.0.0 or newer is required.
- Commands, permissions, config keys, the table and the central routes did not change.

- Added root `skills/` for other plugins and `add-provider-function`; repository skills now
  stand alone.

See [[0006-one-api-file]].
