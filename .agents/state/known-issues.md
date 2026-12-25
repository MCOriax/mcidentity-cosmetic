---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-cosmetic repository.
tags:
  - agents/state
updated: 2026-12-25
---

# Known Issues

## No pull request build in CI ^no-pr-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only `publish.yml` and `release.yml` exist, so nothing builds or tests a pull request.
- **Workaround:** Run the gates locally ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]

## Only SQLite has a real round-trip test ^sqlite-only-roundtrip

- **Where:** `common/src/test/`
- **Symptom:** `SQLiteCosmeticRoundTripTest` runs against a real database file; the central backend is covered by `MCIdentityCosmeticCentralServerTest`. MySQL, PostgreSQL and MongoDB have no round-trip test.
- **Workaround:** Review backend parity by hand ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]

## Two writes of another plugin can be stored out of order ^same-field-race

- **Where:** `MCIdentityCosmeticProvider#saveSkin` and `#saveAura` on MySQL, PostgreSQL, MongoDB and `central`
- **Symptom:** These backends run several writes at once. A plugin that saves the same field of the same player twice within milliseconds can see either value stored. `/cosmetic` is not affected: `MCIdentityCosmeticService` allows one change per player at a time.
- **Workaround:** Wait for the future of the first write. The Javadoc says so. An order inside the plugin would need its own queue for a case no caller has.
- **Evidence:** `AbstractServerSqlCosmeticDB` (`POOL_SIZE`), `MongoDB`
