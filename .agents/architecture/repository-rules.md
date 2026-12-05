---
name: Repository Rules
description: The rules that hold for every change in MCIdentityCosmetic and the file that owns each one.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[repository-map]]"
source-paths:
  - gradle.properties
updated: 2026-12-05
---

# Repository Rules

Orientation is in [[repository-map]].

| Rule | Owner |
|---|---|
| Touch only `identity_equipped_cosmetics`, never another plugin's table. | [[storage-ownership]] |
| Key every row by the player UUID; the worn profession only gates access. | [[cosmetic-data-model]] |
| Keep `api`, `common` and `tools` pure Java. | [[module-isolation]] |
| Never block a game or region thread; schedule through `Schedulers`. | [[folia-threading-model]] |
| Bind every SQL value; take column names from `CosmeticSchema`. | [[sql-injection-prevention]] |
| Keep the build scopes and shading intact. | [[gradle-multi-project-rules]] |
| Update the wiki page that describes a change in the same commit. | [[documentation-placement]] |

## Conventions

* Package root `io.github.mcoriax.mcidentitycosmetic`, then the module name.
* Always the committed Gradle wrapper, never a system `gradle`.
* Every `plugin.yml` uses `${name}` and `${version}` tokens filled at build time; never
  hardcode a value into one.
* `project-version` in `gradle.properties` is the only version carrier; never change it
  without the owner's approval. `mcidentity-core-version` beside it is the core version
  compiled against.
* `build/`, `**/build/`, `out/` and `.gradle/` are generated and git-ignored.
  `gradle/wrapper/gradle-wrapper.jar` is committed on purpose.
