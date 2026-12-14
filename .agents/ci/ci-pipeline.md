---
name: Verification Gates
description: The checks a MCIdentityCosmetic change must pass locally, and what the GitHub workflows actually run.
tags:
  - agents/domain
  - area/ci
related:
  - "[Publish a Release](../skills/publish-release/SKILL.md)"
source-paths:
  - .github/workflows/
updated: 2026-12-05
---

# Verification Gates

## What GitHub runs

`.github/workflows/` holds only `publish.yml` and `release.yml`, both callers of the shared
`MCEngine/actions` workflows ([Publish a Release](../skills/publish-release/SKILL.md)).
No workflow builds or tests a pull request, so the gates below are run locally.

## Gates

1. **Build.** `./gradlew build` succeeds, including the engine's shaded jar.
2. **Tests.** The suites in `api`, `common`, `tools`, `bukkit` and the platform modules
   pass. A storage change ships with a test that fails without it.
3. **Backend parity.** A schema or query change is covered for every backend, not only
   SQLite. Check that:
   - every contract method is implemented by every backend;
   - every backend creates the same tables and columns;
   - no SQL names a table other than `identity_equipped_cosmetics` and none joins onto another plugin's table ([[storage-ownership]]);
   - every value is a bound parameter and every identifier comes from `CosmeticSchema` ([[sql-injection-prevention]]);
   - reads fall back to a neutral value on failure while schema initialization does not ([[safe-degradation]]).
4. **Shading.** The engine jar carries a single `plugin.yml` and none of the compile-only
   dependencies ([[engine-jar-export]]).
5. **Docs.** The affected `wiki/` page and any `.agents/` file the change makes inaccurate are updated ([Maintain Agent Docs](../skills/maintain-agent-docs/SKILL.md)).

Only SQLite has a round-trip test (`SQLiteCosmeticRoundTripTest`, against a real database
file); the central backend is covered by `MCIdentityCosmeticCentralServerTest`.
