---
name: Agent Entry File
description: Summary of the MCIdentityCosmetic repository and the links to its detailed agent files.
---

# MCIdentityCosmetic

MCIdentityCosmetic is an add-on to the core MCIdentity plugin. It lets a player wear a
skin (head texture) and an aura on SpigotMC, PaperMC and Folia, shipped as one universal
jar. It is a Java 25 Gradle multi-project and owns one table,
`identity_equipped_cosmetics`. Branching, commits, pull requests and the plan workflow
follow the owner's shared conventions and are not restated in this repository.

## Modules

| Module | Role |
|---|---|
| `api` | Pure-Java contracts and records. Published. |
| `common` | Storage backends, central server client, provider. Published. |
| `tools` | MCAgents AI tool, bound reflectively. Bundled, not published. |
| `bukkit` | Shared plugin core: lifecycle, commands, GUI, scheduling, MCIdentity and MCAgents bridges. Published. |
| `platforms:spigotmc`, `papermc`, `foliamc` | Thin entry points. |
| `platforms:engine` | The universal jar. |

## Key boundaries

* MCIdentity 5.0.0 or newer is a hard dependency; the only thing read from it is the worn
  profession.
* Cosmetics are keyed by the player UUID, and no other plugin's table is touched.
* `api`, `common` and `tools` never import a platform type; nothing blocks a game thread.

## Where to read next

| Need | File |
|---|---|
| Every index | [`.agents/index/root-index.md`](.agents/index/root-index.md) |
| Modules, classes, commands, tests | [`.agents/wiki/context/repository-map.md`](.agents/wiki/context/repository-map.md) |
| Rules for any change | [`.agents/rules/repository.md`](.agents/rules/repository.md) |
| The table and its columns | [`.agents/knowledge/cosmetic-data-model.md`](.agents/knowledge/cosmetic-data-model.md) |
| Storage backends | [`.agents/architecture/storage-abstraction.md`](.agents/architecture/storage-abstraction.md) |
| MCIdentity integration | [`.agents/knowledge/mcidentity-integration.md`](.agents/knowledge/mcidentity-integration.md) |
| Threading on Folia | [`.agents/knowledge/folia-threading-model.md`](.agents/knowledge/folia-threading-model.md) |
| Build wiring and shading | [`.agents/dependencies/gradle-multi-project-rules.md`](.agents/dependencies/gradle-multi-project-rules.md) |
| Which wiki page to update | [`.agents/rules/documentation-placement.md`](.agents/rules/documentation-placement.md) |
| Prior work and decisions | [`.agents/index/memory-index.md`](.agents/index/memory-index.md) |
