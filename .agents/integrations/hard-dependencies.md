---
name: Plugin Dependencies
description: The plugins MCIdentityCosmetic depends on at runtime, the minimum versions, and what happens when one is missing.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[mcidentity-integration]]"
source-paths:
  - bukkit/src/main/resources/plugin.yml
  - bukkit/
updated: 2027-01-01
---

# Plugin Dependencies

## Hard

| Plugin | Declared | Supplies |
|---|---|---|
| `MCLibs` 0.15.0 or newer | `depend` in `plugin.yml` | Scheduler, chat messages, the agent contract |
| `MCIdentity` 9.0.0 or newer | `depend` in `plugin.yml` | The loaded-player check and the storage helpers |

* The server refuses to load this plugin when one is missing.
* `MINIMUM_CORE_VERSION` in `MCIdentityCosmeticLifecycle` is the MCIdentity floor. At enable
  time the plugin looks for the core class `IdentityDisplay`, new in 9.0.0; without it the
  plugin logs a severe message and disables itself.
* Neither plugin is ever bundled or shaded. Compile-time artifacts:
  [[mcidentity-integration]]. The reason is in [[0005-shared-code-from-mclibs-and-mcidentity]].
* Do not add another hard dependency without an explicit decision from the owner.

## Soft

`softdepend: [MCAgents, MCMultiverse, MCRealm]`. MCAgents 9.0.0 or newer receives the
read-only `get_my_cosmetics` AI tool through the MCLibs `AgentServices`, which also
resolves `global` values of the `agents` settings of MCLibs. An older MCAgents is ignored.
MCMultiverse and MCRealm are listed only so they enable first when installed.
