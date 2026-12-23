---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-cosmetic repository.
tags:
  - agents/state
updated: 2026-12-22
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

## A failed save is reported as saved ^failed-save-reported

- **Where:** `bukkit/.../MCIdentityCosmeticService.java`, `common/` backends
- **Symptom:** A write that fails is logged but completes normally, so the player still reads that the skin or aura was updated.
- **Workaround:** Look for `Database write failed` in the console, or the central server's one-line warning.
- **Evidence:** [[safe-degradation]]

## Two quick changes of one field can be stored out of order ^same-field-race

- **Where:** MySQL, PostgreSQL, MongoDB and `central`
- **Symptom:** These backends run several writes at once. Two saves of the same field for the same player within milliseconds can be stored in either order. A skin and an aura never affect each other, and SQLite writes in order.
- **Workaround:** Repeat the command.
- **Evidence:** `AbstractServerSqlCosmeticDB` (`POOL_SIZE`), `MongoDB`

## The menu is recognised by its title ^menu-by-title

- **Where:** `bukkit/.../listeners/CosmeticGuiListener.java`
- **Symptom:** Clicks are blocked in every inventory titled `Cosmetic GUI`, so a chest a player renamed to that text is locked too.
- **Workaround:** Rename the chest.
- **Evidence:** `CosmeticGuiListener`
