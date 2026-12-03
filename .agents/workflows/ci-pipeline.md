---
name: Verification Gates
description: The checks a MCIdentityCosmetic change must pass locally, and what the GitHub workflows actually run.
---

# Verification Gates

## What GitHub runs

`.github/workflows/` holds only `publish.yml` and `release.yml`, both callers of the shared
`MCEngine/actions` workflows (see
[`../deploy/github-packages-publishing.md`](../deploy/github-packages-publishing.md)).
No workflow builds or tests a pull request, so the gates below are run locally.

## Gates

1. **Build.** `./gradlew build` succeeds, including the engine's shaded jar.
2. **Tests.** The suites in `api`, `common`, `tools`, `bukkit` and the platform modules
   pass. A storage change ships with a test that fails without it.
3. **Backend parity.** A schema or query change is covered for every backend, not only
   SQLite. [`../tools/schema-parity-validator.json`](../tools/schema-parity-validator.json)
   lists the checks.
4. **Shading.** The engine jar carries a single `plugin.yml` and none of the compile-only
   dependencies ([`../deploy/engine-jar-export.md`](../deploy/engine-jar-export.md)).
5. **Docs.** The affected `wiki/` page and any index for an added or removed file are
   updated.

Only SQLite has a round-trip test (`SQLiteCosmeticRoundTripTest`, against a real database
file); the central backend is covered by `MCIdentityCosmeticCentralServerTest`.
