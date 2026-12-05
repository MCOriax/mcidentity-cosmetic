---
name: 2026-10-30 Plugin Refactor
description: Record of the command-permission audit, the single-responsibility refactor, and release 0.4.0 of MCIdentityCosmetic.
tags:
  - agents/history
  - area/tasks
date: 2026-10-30
---

# 2026-10-30 Plugin Refactor

*Opened on project version 0.3.0.*

*Closed on version 0.4.0, cut with the owner's approval.*

**Status:** done — 3 of 3

## Goal

Every `/cosmetic` subcommand is guarded by the node `plugin.yml` declares for it, and
the largest multi-responsibility classes are split so each file has one job — with no
change to config keys, the schema, the `api` module, messages, or behaviour beyond the
permission fix.

## Objective

* Each subcommand handler checks its own node; tab completion, help and the GUI hide
  what the sender lacks; every checked node is declared in all four `plugin.yml` files.
* `AbstractMCIdentityCosmeticPlugin`, `AbstractSqlCosmeticDB`, `MongoDB` and
  `MCIdentityCosmeticCommand` are split by responsibility, `./gradlew build` green.
* Release 0.4.0 merges from `release/0.4.0`; Publish and Release are green.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Version | `0.4.0`, chosen in the cross-repository plan: a permission fix is a new surface. |
| MCIdentity floor | Unchanged (`mcidentity-core-version=4.7.0`); nothing here needs 4.11.0. |
| Legacy `mcidentitycosmetic.admin` | Declared (op, children skin and aura) and accepted in code, because the docs had told owners to grant it. |
| Command-level `permission:` in `plugin.yml` | Not set: `info` must keep working for a player whose `use` was revoked. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Require each subcommand's node | `refactor/command-permissions` | #34 |
| 2 | Split oversized classes | `refactor/single-responsibility` | #35 |
| 3 | Release | `release/0.4.0` | #36 |

## Entries

### Task 1 — refactor/command-permissions

Audit of `/cosmetic` (the only command; no console-only path, no other registration):

| Command | Node | Default | Why |
|---|---|---|---|
| `/cosmetic` | `mcoriax.mcidentity.cosmetic.command.use` | true | Opens a read-only menu of the sender's own identity |
| `/cosmetic info` | `mcoriax.mcidentity.cosmetic.command.info` | true | Reads the sender's own identity only |
| `/cosmetic skin` | `mcoriax.mcidentity.cosmetic.command.skin` | op | Writes an arbitrary texture blob to storage |
| `/cosmetic aura` | `mcoriax.mcidentity.cosmetic.command.aura` | op | Writes an arbitrary aura code to storage |

* Bug fixed: `require()` returned true on refusal, so every handler ran for a sender
  without its node; skin and aura were in fact gated by `.admin` instead of their own
  nodes. Each arm now short-circuits on refusal.
* Tab completion offered `clear` for `aura` on the skin node; it now uses the aura node.
  Help lines are filtered by node; the GUI's skin/aura hint shows only to holders.
* `Permissions.has` honours legacy `mcidentitycosmetic.admin` for skin and aura; the
  node is declared in all four `plugin.yml` files, and the `*` wildcard now lists
  every child.
* `PermissionsTest` and `MCIdentityCosmeticCommandTest` added; `wiki/reference/commands.md`
  rewritten, `wiki/guides/testing.md` lists the tests.
* Next: task 2 splits the hot-spot classes.

### Task 2 — refactor/single-responsibility

* `common/db`: `DatabaseExecutor` (daemon pool, log-and-fall-back reads and writes,
  throwing schema init) replaces the copies in `AbstractSqlCosmeticDB` and `MongoDB`;
  `CosmeticSchema` holds the table, columns, the CREATE TABLE the three SQL dialects
  repeated, and the `ON CONFLICT` upsert SQLite and PostgreSQL shared.
* `bukkit/commands`: `MCIdentityCosmeticCommand` (211 lines) is now a dispatcher over
  `CosmeticSubcommand` — `OpenMenuSubcommand`, `InfoSubcommand`, and `SetCosmeticSubcommand` (one class,
  built twice by `skin()` and `aura()`, since the two differ only in wording), all over
  `PlayerSubcommand`, which holds the fixed description and refuses non-players.
  `MCIdentityCosmeticService.withActiveCosmetics` is the one identity-then-read path the
  menu and `info` share. MySQL and PostgreSQL share `AbstractServerSqlCosmeticDB`; the
  schema and the `ON CONFLICT` upsert are the base class defaults. (SonarCloud flagged
  3.1–3.3% duplication on new code until these went in.) The tab completer takes
  the same list.
* `AbstractMCIdentityCosmeticPlugin` 328 -> ~215 lines: `storage/CosmeticStorage`
  (backend creation, provider install, schema retry ticker, shutdown) and
  `config/DatabaseOptions` (section lookup and SQLite path) moved out.
* Messages, config keys, schema and the `api` module are unchanged. `DatabaseOptionsTest`
  added; repository map, architecture and testing pages updated.
* Next: the release task.

### Task 3 — release/0.4.0

Cut version 0.4.0 with the owner's approval: `project-version` bumped,
`wiki/logs/0/4/0/CHANGELOG.md` covers #34 and #35, and the logs index gains the 0.4.0
row plus the 0.3.0 row the previous release left out. Repository state updated; the
record is closed. Publish tags `v0.4.0` when this branch's pull request merges.
