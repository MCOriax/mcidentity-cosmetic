---
name: Feature Implementation Steps
description: The bottom-up order for implementing an MCIdentityCosmetic feature across api, common, bukkit and the platform modules.
---

# Feature Implementation Steps

Work bottom-up so each layer is testable before the next depends on it.

1. **Contract (`api`).** Add or extend the model or interface.
2. **Persistence (`common`).** Extend `IMCIdentityCosmeticDB` and implement it in every
   backend in the same change.
3. **Schema.** Check [`../database/schema-migrations.md`](../../database/schema-migrations.md)
   before touching a column.
4. **Platform wiring (`bukkit`).** GUI, listeners, commands (one `CosmeticSubcommand` per
   subcommand), events, MCAgents bridge. Follow
   [`../knowledge/folia-threading-model.md`](../../knowledge/folia-threading-model.md).
5. **Entry points (`platforms:*`).** Only if the feature needs new registration or a new
   `plugin.yml` entry; keep every `plugin.yml` in step.
6. **Docs.** Update the wiki page named in
   [`../rules/documentation-placement.md`](../../rules/documentation-placement.md) and the
   index for any file added or removed, in the same commit.

Before starting, confirm the feature belongs to this add-on and not to the core plugin, and
whether a config setting would do instead of a new column.
