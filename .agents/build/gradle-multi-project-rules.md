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
updated: 2026-12-05
---

# Gradle Build Rules

## Modules

`settings.gradle` includes eight: `api`, `common`, `bukkit`, `tools`,
`platforms:spigotmc`, `platforms:papermc`, `platforms:foliamc`, `platforms:engine`.

## Build logic

* The root `build.gradle` applies the `io.github.mcengine.build-logic` convention plugin
  (group and version from `gradle.properties`, Java 25 toolchain, UTF-8, GitHub Packages
  publishing, Shadow) and pins a newer `com.gradleup.shadow` (9.6.1) than the one the
  convention plugin brings. The foojay resolver in `settings.gradle` downloads the JDK.
* Configuration cache, parallel execution and build cache are on in `gradle.properties`.
  Capture values at configuration time; `exportJar` in `platforms/engine/build.gradle`
  shows the pattern.

## Repositories and credentials

The convention plugin resolves from GitHub Packages (`MCEngine/gradle-plugin`), and the
root build adds `MCOriax/mcidentity` restricted to `mcidentity-common` and
`mcidentity-bukkit`. Both read `GITHUB_ACTOR` and `GITHUB_TOKEN`, so every build needs
them. Platform APIs come from the SpigotMC and PaperMC repositories.

## Scoping

* Platform APIs are always `compileOnly`; the server provides them. `bukkit` and
  `platforms:spigotmc` use `spigot-api`, `platforms:papermc` `paper-api`,
  `platforms:foliamc` and `platforms:engine` `folia-api`.
* Database drivers are `compileOnly` and listed under `libraries` in `plugin.yml` so the
  server downloads them; never shade one.
* `api`, `common`, `bukkit` and `tools` are `compileOnly` inside each `platforms:*` module
  and are shaded exactly once, by `platforms:engine`.
* The MCIdentity artifacts are `compileOnly`, `transitive = false`.

## Shading

* Only `platforms:engine` produces a distributable artifact, `MCIdentityCosmetic`. The
  three platform modules disable their thin jar and write a shadow jar to its path.
* `platforms:engine` declares `dependsOn` on each platform's `shadowJar` for both its
  `compileJava` and its `shadowJar`; Gradle does not infer this, so keep those lines.
* The engine keeps only its own `plugin.yml` and excludes every copy from a bundled jar.
  A new bundled dependency that ships a `plugin.yml` reintroduces the collision.
