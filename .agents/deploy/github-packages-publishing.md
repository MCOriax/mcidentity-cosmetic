---
name: GitHub Packages Publishing
description: Which MCIdentityCosmetic modules publish to GitHub Packages, under which coordinates, and how a publish is triggered.
---

# GitHub Packages Publishing

* Published modules: `api`, `common` and `bukkit`, each with its own `mavenJava`
  publication. Artifacts are named `mcidentity-cosmetic-{module}` under group
  `io.github.mcoriax`, at `project-version` from `gradle.properties`.
* Repository, POM metadata and credentials come from the `io.github.mcengine.build-logic`
  convention plugin; the target is `https://maven.pkg.github.com/MCOriax/mcidentity-cosmetic`.
* `tools` and the platform modules are never published; they are shaded into the plugin
  jar ([`engine-jar-export.md`](engine-jar-export.md)).
* Locally: `./gradlew publish` with `GITHUB_ACTOR` and `GITHUB_TOKEN` (`write:packages`).
* In CI: `.github/workflows/publish.yml` calls `MCEngine/actions` publish when a
  `release/*` pull request merges into `master`, or on manual dispatch.
  `.github/workflows/release.yml` then creates the GitHub release.
