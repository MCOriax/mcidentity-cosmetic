---
name: 0004 Adopt the Shared Gradle Convention Plugin
description: The root build applies io.github.mcengine.build-logic instead of copied build logic.
tags:
  - agents/decision
  - area/build
date: 2026-11-08
status: accepted
related:
  - "[[gradle-multi-project-rules]]"
  - "[[2026-11-08-gradle-plugin-adoption]]"
---

# 0004 Adopt the Shared Gradle Convention Plugin

## Context

The root `build.gradle` carried build logic copied from sibling plugins.

## Decision

The root `build.gradle` applies `io.github.mcengine.build-logic` 0.3.0 from the Gradle Plugin Portal and keeps only an `mcengineBuild { }` block for local differences. No module names a Shadow version.

## Consequences

- Group, version, Java toolchain, server APIs, JUnit, module wiring, publishing and Shadow come from the plugin.
- Builds need `GITHUB_ACTOR` and `GITHUB_TOKEN`.

## Evidence

- `build.gradle`, `settings.gradle`
- [[2026-11-08-gradle-plugin-adoption]]
