---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-cosmetic repository.
tags:
  - agents/state
updated: 2026-12-05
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
