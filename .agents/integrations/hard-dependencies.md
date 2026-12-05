---
name: Plugin Dependencies
description: The plugins MCIdentityCosmetic depends on at runtime, the minimum MCIdentity version, and what happens when one is missing.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[mcidentity-integration]]"
source-paths:
  - platforms/engine/src/main/resources/plugin.yml
  - bukkit/
updated: 2026-12-05
---

# Plugin Dependencies

## Hard

| Plugin | Declared | Owns | Without it |
|---|---|---|---|
| `MCIdentity` | `depend` in every `plugin.yml` | The worn profession and the shared scheduler types | The plugin logs a severe message and disables itself. |

* The minimum core is **5.0.0** (`MINIMUM_CORE_VERSION` in
  `AbstractMCIdentityCosmeticPlugin`), the first release with profession wearing. At
  enable time the plugin probes the core's `PlatformScheduler` and `ProfessionWearing`
  classes; on an older core it logs a severe message and disables itself rather than
  failing with a class-loading error.
* The `central` database type uses the core's `CentralHttpClient`; without it the backend
  refuses with a clear message.
* MCIdentity is never bundled or shaded. Compile-time artifacts:
  [[mcidentity-integration]].
* Do not add a second hard dependency without an explicit decision from the owner.

## Soft

`softdepend: [MCAgents, MCMultiverse, MCRealm]`. MCAgents, when installed, receives the
read-only `get_my_cosmetics` AI tool through `bukkit/bridge/mcagents/MCAgentsToolRegistrar`;
`bukkit/config/MCAgentsGlobal` resolves `global` values in the `agents` config block from
MCAgents. MCMultiverse and MCRealm are listed only so they enable first when installed.
