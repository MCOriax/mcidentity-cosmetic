---
name: Server Jar Export
description: How the universal MCIdentityCosmetic jar is built, and what to check before shipping it.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - bukkit/
updated: 2026-12-24
---

# Server Jar Export

The `MCIdentityCosmetic-{version}.jar` built by `bukkit` is the only artifact
server owners install.

## Procedure

1. `./gradlew build`. The `shadowJar` of `bukkit` runs as part of `build`.
2. Take the jar from `build/libs/`. Released jars are attached to the
   GitHub release.

## Checks before shipping

* The jar contains exactly one `plugin.yml`.
* No Bukkit, Paper, Folia, MCLibs, MCIdentity or database driver classes are inside it.
* `depend` names every plugin whose classes are used. There is no `libraries` block: MCLibs
  provides the drivers.
* The target server needs what [[hard-dependencies]] lists.
