---
name: 2026-11-14 Profession Wearing
description: Task record for keying skins and auras by the player UUID instead of an identity UUID, for MCIdentity 5.0.0 profession wearing; released as 0.6.0.
tags:
  - agents/history
  - area/tasks
date: 2026-11-14
---

# 2026-11-14 Profession Wearing

**Status:** done

*Opened on project version 0.5.0; closed on 0.6.0.*

## Goal

MCIdentity 5.0.0 drops identities: a player has one character, keyed by the player UUID,
and wears one profession at a time. Skins and auras belong to the player.

## Objective

* `IdentitySource`, `ActiveIdentity` and the session cache bridge are removed; the add-on
  reads only `IdentityProvider#getActiveProfession(UUID)` through a `ProfessionSource`, and
  `ActiveProfession(playerUuid, professionCode)` replaces `ActiveIdentity`.
* `identity_equipped_cosmetics` is keyed by `player_uuid` on SQLite, MySQL, PostgreSQL and
  MongoDB; the central route keeps its path and carries the player UUID.
* `MCIdentityCosmeticSetEvent` carries the player UUID.
* `mcidentity-core-version` is 5.0.0.
* No migration and no legacy support: nothing is in production yet.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Migration | None (owner, 2026-11-14): the column is renamed in the create statement only. |
| Table name | `identity_equipped_cosmetics` keeps its name; only the key column changes. |
| Version | `0.6.0`: the API, event and storage key change. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Record the plan | `plan/profession-wearing` | #43 |
| 2 | Key cosmetics by the player | `refactor/profession-wearing` | #44 |
| 3 | Release 0.6.0 | `release/0.6.0` | #45 |

### Task 1 — plan/profession-wearing

Recorded the plan.

### Task 2 — refactor/profession-wearing

* `ProfessionSource` and `ActiveProfession(playerUuid, professionCode)` replace
  `IdentitySource` and `ActiveIdentity`; `MCIdentityProfessionSource` reads
  `getActiveProfession` instead of the session cache.
* `identity_equipped_cosmetics` keys by `player_uuid`; `MCIdentityCosmeticSetEvent` carries
  `getPlayerUuid()`.
* The enable check needs MCIdentity 5.0.0 (`ProfessionWearing` in the core bukkit module).
* Wiki, README, knowledge pages and plugin.yml reworded. Compiled locally with JDK 21; all 61
  tests pass.

### Task 3 — release/0.6.0

`project-version` 0.6.0, `wiki/logs/0/6/0/CHANGELOG.md` and its logs index row, record closed.
