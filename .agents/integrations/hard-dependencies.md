---
name: Plugin Dependencies
description: The plugins MCIdentityCosmetic depends on at runtime, the minimum versions, and what happens when one is missing.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[mcidentity-integration]]"
source-paths:
  - platforms/engine/src/main/resources/plugin.yml
  - bukkit/
updated: 2026-12-24
---

# Plugin Dependencies

## Hard

| Plugin | Declared | Supplies |
|---|---|---|
| `MCLibs` 0.5.0 or newer | `depend` in `plugin.yml` | Scheduler, chat messages, the agent contract |
| `MCIdentity` 7.0.0 or newer | `depend` in `plugin.yml` | The worn profession and the storage helpers |

* The server refuses to load this plugin when one is missing.
* `MINIMUM_CORE_VERSION` in `MCIdentityCosmeticLifecycle` is the MCIdentity floor. At enable
  time the plugin looks for the core class `IdentityServer`, new in 7.0.0; without it the
  plugin logs a severe message and disables itself.
* Neither plugin is ever bundled or shaded. Compile-time artifacts:
  [[mcidentity-integration]]. The reason is in [[0005-shared-code-from-mclibs-and-mcidentity]].
* Do not add another hard dependency without an explicit decision from the owner.

## Soft

`softdepend: [MCAgents, MCMultiverse, MCRealm]`. MCAgents 7.0.0 or newer receives the
read-only `get_my_cosmetics` AI tool through the MCLibs `AgentServices`, which also
resolves `global` values in the `agents` config block. An older MCAgents is ignored.
MCMultiverse and MCRealm are listed only so they enable first when installed.
