---
name: feature-implementation-steps
description: Build a feature in MCIdentityCosmetic bottom-up through api, common, bukkit and the platform modules. Use for any change that adds behaviour.
metadata:
  tags: agents/skill area/features
  related: "module-isolation schema-migrations documentation-placement"
  updated: "2026-12-14"
---

# Implement a Feature

Adds behaviour layer by layer so each layer is testable before the next depends on it.

## When to Use

- A change adds or alters behaviour in any module.

## Prerequisites

- Confirm the feature belongs to this add-on and not to the core plugin, and whether a config setting would do instead of a new column.

## Steps

1. Contract in `api`: add or extend the model or interface ([[provider-contract]]).
2. Persistence in `common`: extend `IMCIdentityCosmeticDB` and implement it in every backend in the same change ([[storage-abstraction]]).
3. Schema: read [[schema-migrations]] before touching a column.
4. Platform wiring in `bukkit`: GUI, listeners, commands (one `CosmeticSubcommand` per subcommand), events and the MCAgents bridge. Follow [[folia-threading-model]].
5. Entry points in `platforms:*`: only if the feature needs new registration or a `plugin.yml` entry. Keep every `plugin.yml` in step.
6. Docs: update the wiki page named in [[documentation-placement]] and any `.agents/` file the change makes inaccurate ([Maintain Agent Docs](../maintain-agent-docs/SKILL.md)).

## Verification

```bash
./gradlew build
```

## Related

- [Build and Test](../build-and-test/SKILL.md)
