---
name: Repository Rules
description: The rules that hold for every change in MCIdentityCosmetic and the file that owns each one.
---

# Repository Rules

Orientation is in [`../wiki/context/repository-map.md`](../wiki/context/repository-map.md).

| Rule | Owner |
|---|---|
| Touch only `identity_equipped_cosmetics`, never another plugin's table. | [`../architecture/storage-ownership.md`](../architecture/storage-ownership.md) |
| Key every row by the player UUID; the worn profession only gates access. | [`../knowledge/cosmetic-data-model.md`](../knowledge/cosmetic-data-model.md) |
| Keep `api`, `common` and `tools` pure Java. | [`../architecture/module-isolation.md`](../architecture/module-isolation.md) |
| Never block a game or region thread; schedule through `Schedulers`. | [`../knowledge/folia-threading-model.md`](../knowledge/folia-threading-model.md) |
| Bind every SQL value; take column names from `CosmeticSchema`. | [`../database/sql-injection-prevention.md`](../database/sql-injection-prevention.md) |
| Keep the build scopes and shading intact. | [`../dependencies/gradle-multi-project-rules.md`](../dependencies/gradle-multi-project-rules.md) |
| Update the wiki page that describes a change in the same commit. | [`documentation-placement.md`](documentation-placement.md) |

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
