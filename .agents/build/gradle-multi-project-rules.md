---
name: Gradle Build Rules
description: The MCIdentityCosmetic module list, dependency scopes, repositories, and shading rules the Gradle build relies on.
tags:
  - agents/domain
  - area/build
related:
  - "[[engine-jar-export]]"
source-paths:
  - build.gradle
  - settings.gradle
  - gradle.properties
updated: 2026-12-22
---

# Gradle Build Rules

## Modules

`settings.gradle` includes five: `api`, `common`, `tools`, `bukkit` and `platforms:engine`.

## Build logic

* The root `build.gradle` applies the `io.github.mcengine.build-logic` convention plugin
  0.3.0 from the Gradle Plugin Portal. With `pluginName` set it supplies the group and
  version from `gradle.properties`, the Java 25 toolchain, UTF-8, the SpigotMC and PaperMC
  repositories, `spigot-api` for `bukkit`, `folia-api` for `platforms:engine`, JUnit
  Jupiter, publishing, Shadow, the `plugin.yml` expansion and the links from `bukkit` and
  `platforms:engine` to the other modules.
* A module's `build.gradle` holds only what the plugin does not supply. `api` and `platforms/engine`
  have none.
* A `compileOnly` dependency is on the test classpath too.
* The foojay resolver in `settings.gradle` downloads the JDK.
* Configuration cache, parallel execution and build cache are on in `gradle.properties`.

## Repositories and credentials

`packageRepositories` in `build.gradle` names the GitHub Packages registries the build
reads. They need `GITHUB_ACTOR` and `GITHUB_TOKEN`, so every build does.

## Scoping

* Server APIs are always `compileOnly`; the server provides them.
* Database drivers are `compileOnly` and listed under `libraries` in `plugin.yml` so the
  server downloads them; never shade one. Compile against the version listed there.
* The MCLibs artifacts (`plugin-libs-*` 0.1.0) and the MCIdentity artifacts
  (`mcidentity-core-version`) are `compileOnly`; the server has both plugins.
* Files a test reads from another module are declared as inputs in `bukkit/build.gradle`,
  or Gradle skips the test after a change to them.

## Shading

`platforms:engine` produces the only distributable artifact, `MCIdentityCosmetic`, with
`api`, `common`, `tools` and `bukkit` inside.
