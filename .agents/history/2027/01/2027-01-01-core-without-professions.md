---
name: Core Without Professions
description: MCIdentityCosmetic 0.15.0 runs on the MCIdentity 9.0.0 core and no longer asks for a worn profession.
tags:
  - agents/history
date: 2027-01-01
---

# Core Without Professions

MCIdentity 9.0.0 moved professions out of the core.

- A loaded core session replaces the worn-profession gate: [[0009-no-profession-gate]].
- `get_my_cosmetics` no longer reports a profession.
- The minimum core is 9.0.0, found by the class `IdentityDisplay`.
- Version 0.15.0.

## Verification

- Tests pass with a JDK 21 stand-in build. The Gradle build on JDK 25 and a live server were not run.
