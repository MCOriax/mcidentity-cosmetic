---
name: 2026-08-29 Agents Setup
description: Record of the AGENTS-SETUP task that adopted the centralized index layout, the agent wiki tree, and the auto-activation contract.
tags:
  - agents/history
  - area/tasks
date: 2026-08-29
---

# 2026-08-29 Agents Setup

**Date:** 2026-08-29
**Mode:** B — consuming repository, shared set resolved through the
`lxagents-agents-base` connector.
**Base branch:** `master`
**Requested by:** the user — "set up the agent instruction system, check for
duplicated agent instructions".

## Goal

Bring this repository onto the current shared architecture. It was scaffolded
before indexes moved to `.agents/index/`, so it still routed through `INDEX.md`
files, carried no agent wiki tree, and had an `AGENTS.md` without the
auto-activation contract or the trigger table.

## Objective

Done when: no `INDEX.md` exists anywhere; every index is
`.agents/index/{scope}-index.md`; `.agents/wiki/context/repository-map.md`
exists and is filled from real discovery; `AGENTS.md` carries the connector
bootstrap verbatim, the auto-activation contract, the row-for-row trigger table
and the canonical discovery block; the two seed memory files exist and are
indexed; and no folder forbidden to a consumer remains under `.agents/`.

## Detail and boundaries

* **No plugin behavior changes.** No file under `api/`, `common/`, `bukkit/`,
  or `platforms/` is touched.
* **No version bump.** `project-version=0.0.0` stays, and no new
  `wiki/logs/{M}/{m}/{p}/` directory is created — the release task appends to
  the existing `0/0/0` changelog.
* **No shared content vendored.** Nothing readable from `agents://` is copied
  in.
* The `wiki/` page bodies are already accurate and are left alone; only their
  routing moves.

## Duplicate-instruction audit

Run first, at the user's explicit request, per
`../../../.agents` → `agents://rules/duplicate-instruction-audit.md`.

29 candidates under `.agents/` after the audit's exclusions, matched against the
27-file shared manifest by frontmatter `name`, then normalized body `sha256`,
then path.

**Result: no file shadows the shared set.** The eleven that did were removed
earlier — see `duplicate-instruction-audit.md`.

Three findings fell outside that strict test and were approved for repair:

| Finding | Why it is not a `name` match | Approved action |
|---|---|---|
| `docs/index-maintenance.md` | Own `name`, but mandates maintaining `INDEX.md` — the thing `agents://rules/directories.md` declares a hard failure. Subject owned by `agents://creators/index-creator.md`. | Delete. |
| `docs/wiki-sync-rules.md` | Own `name`, but all 8 paths in its table are dead, and its subject restates `agents://rules/change-propagation.md`. | Rewrite down to the two genuinely local rules and relocate. |
| `planning/` and `prompts/` folders | Contents are local, but both folders are shared-only — a consumer may not carry them. | Relocate contents, remove the folders. |

## Decisions

| Decision | Choice |
|---|---|
| Branch naming | Shared convention wins over the harness-assigned `claude/…` branch — tool-preset prefixes and generated suffixes are forbidden by `agents://git/branching-strategy.md`. |
| License | Proprietary/commercial, MCOriax, 2026. Grants use to the organization, to parties written permission is given to, and to buyers. |
| Version | Unchanged at `0.0.0`. |
| `docs/` folder | Retired. Both files were stale; neither subject is local. |

## Tasks

| # | Title | Scope | Branch | Files / areas | PR |
|---|---|---|---|---|---|
| 1 | Task record | This file — the confirmed plan, written before the work | `chore/agents-setup-plan` | `.agents/memory/tasks/` | #11 |
| 2 | Instruction placement | Retire the folders a consumer may not carry; relocate the local content that survives | `chore/instruction-placement` | `.agents/planning/`, `.agents/prompts/`, `.agents/docs/`, `.agents/skills/`, `.agents/wiki/sop/` | #12 |
| 3 | Agent wiki tree | The mandatory orientation page for agents | `docs/agent-wiki` | `.agents/wiki/context/` | #13 |
| 4 | Index system | Replace all four `INDEX.md` with the centralized layout | `refactor/agent-index` | `.agents/index/`, `INDEX.md`, `.agents/INDEX.md`, `wiki/INDEX.md`, `wiki/logs/INDEX.md` | #14 |
| 5 | Root files | Entry point, overview, license | `docs/agents-entry-point` | `AGENTS.md`, `README.md`, `LICENSE` | #15 |
| 6 | Release | State seed, changelog, index rows, close this record | `chore/agents-setup-release` | `.agents/memory/state/`, `wiki/logs/0/0/0/` | #16 |

Task 1 branches from `master`; task `k` branches from task `k-1`. Every task
appends its own entry below in the same commit as its work.

## Progress

### Task 1 — `chore/agents-setup-plan`

Created this record with the confirmed plan, the audit result, and the four
decisions above. Nothing else was written: the plan exists before the work so a
reviewer can check the work against it rather than inferring it from a diff.

Task 2 now depends on the placement decisions recorded here — specifically that
`skills/` receives the implementation-steps template and `.agents/wiki/sop/`
receives the Folia review template, so that `planning/` and `prompts/` can be
removed rather than emptied.

### Task 2 — `chore/instruction-placement`

`.agents/` no longer carries a folder a consuming repository may not have.

* `planning/feature-implementation-steps.md` → `skills/feature-implementation-steps.md`.
  Its step 6 told an agent to bump the version; that contradicted
  `agents://rules/versioning.md` and is now an explicit prohibition instead.
  Its docs step pointed at `INDEX.md` and now points at the placement rule below.
* `prompts/folia-compatibility-check.md` → `wiki/sop/folia-compatibility-check.md`,
  reclassified from a prompt to an agent SOP and renamed to
  `agent-wiki-sop-folia-compatibility-check` to match the agent-wiki pattern.
* `docs/index-maintenance.md` deleted. Nothing local survived it: its whole
  subject was maintaining `INDEX.md`.
* `docs/wiki-sync-rules.md` replaced by `rules/documentation-placement.md`. All
  eight paths in its table were dead and are corrected; the part that restated
  `agents://rules/change-propagation.md` is gone; the two local rules — config
  keys only in `wiki/environments/env.md` with no `.env.example`, and website
  mirroring only from the website repository's own branch — are kept.

`rules/repository.md` was repointed at the moved skill and the new rule.

Correction carried from task 1: that commit added this record without its row in
`.agents/INDEX.md`. The row was folded into task 1 rather than added here, so
each commit stands consistent on its own.

Task 3 now creates `.agents/wiki/context/`, joining the `wiki/sop/` folder this
task introduced.

### Task 3 — `docs/agent-wiki`

Added `.agents/wiki/context/repository-map.md`, the orientation page the setup
procedure makes mandatory and this repository never had.

Filled from real discovery, not assumption: seven modules with their Java file
counts and import boundaries, the five storage backends, the four Gradle
commands and the two environment variables `publish` needs, the runtime and
per-platform entry points, the git-ignored generated paths, and five gotchas
that are only visible in the build files — the `plugin.yml` filtering in the
shaded jar, the explicit `shadowJar` ordering, the qualified `artifactId`, the
MCIdentity hard dependency floor, and Folia scheduling.

The page links to `wiki/information/architecture.md` and `wiki/guides/testing.md`
for the underlying facts rather than restating them, per the two-wiki rule.

Noted while writing, not acted on: `.agents/workflows/ci-pipeline.md` describes
gates that no `.github/workflows/` enforces, because the directory does not
exist. Recorded in the map as a gotcha and raised as a discovery finding.

### Task 4 — `refactor/agent-index`

Routing moved to the centralized layout. All four `INDEX.md` files are gone —
`INDEX.md`, `.agents/INDEX.md`, `wiki/INDEX.md`, `wiki/logs/INDEX.md` — and six
indexes now live in `.agents/index/`:

| Index | Owns |
|---|---|
| `root-index.md` | Every local index, the shared router, the override table |
| `agents-index.md` | The 15 local instruction folders, one section each |
| `agent-wiki-index.md` | `.agents/wiki/` — `context/` and `sop/` |
| `project-wiki-index.md` | `wiki/`, excluding `logs/` |
| `memory-index.md` | `.agents/memory/` |
| `logs-index.md` | `wiki/logs/`, newest version first |

No scope crosses the split threshold: no local folder holds more than ten files
and none has subfolders, so every scope is listed inline rather than earning a
child index. `logs-index.md` is a child of `project-wiki-index.md`, which is the
one nesting the shape calls for.

The override table is present and empty, which is a statement rather than a
placeholder: the audit found no local file whose `name` collides with a shared
one, so this repository consumes the shared set unchanged.

Live references to the deleted files were repaired in this commit rather than
left dangling: `README.md` now points at `project-wiki-index.md`, and
`.agents/workflows/ci-pipeline.md` no longer tells an agent to update a file the
placement rule forbids. `AGENTS.md` had its routing paths repointed so nothing
dangles; task 5 rewrites it in full.

Left unchanged on purpose: the `INDEX.md` mentions inside
`wiki/logs/0/0/0/CHANGELOG.md` and `memory/tasks/duplicate-instruction-audit.md`.
Both are historical records of what the repository was at the time, and editing
them would falsify the record rather than fix a link.

`memory-index.md` deliberately carries no `State` section yet — task 6 creates
`repository-state.md` and adds its row in the same commit, so no index row here
points at a file that does not exist.

### Task 5 — `docs/agents-entry-point`

`AGENTS.md` rewritten from an overview into an activation contract. It now
carries, in the order the setup procedure names them: the connector bootstrap
reproduced verbatim from `agents://rules/mcp-connector.md`, the auto-activation
contract, the trigger table, the reading order, the routing protocol, the iron
rule, the placement summary, the canonical discovery block, the version rule,
and the no-session-links rule. No rule body is stated in it — every row points
somewhere.

The trigger table mirrors `agents://rules/auto-activation.md` row-for-row, in
order and unedited, then appends 24 local rows so this repository's own
instructions actually fire. Every local instruction file has a row; without them
the local set would sit unread behind an index nothing routes to. The four
mandatory standard files are deliberately **not** rows — they load
unconditionally, and the always-on paragraph above the table is what carries
them. The discovery protocol is the one that would go missing otherwise, since
it has no trigger row by design.

`README.md` gained the "Working with agents" line naming the connector, and its
license line now states the terms rather than only linking the file. Its
documentation link had already been repointed in task 4.

`LICENSE` replaced the `# License` placeholder with the commercial license the
user specified: proprietary, MCOriax, 2026, granting use to the organization
itself, to a party holding its written permission, and to a buyer — with the
definitions, restrictions, ownership, third-party-component, termination,
warranty, liability, and severability sections a commercial grant needs to be
readable as one.

### Task 6 — `chore/agents-setup-release`

Closing task. Added `.agents/memory/state/repository-state.md` with its row in
`memory-index.md` in this same commit, completing the two-file memory seed the
setup procedure requires.

Logged the adoption in `wiki/logs/0/0/0/CHANGELOG.md` under `Added`, `Changed`,
and a new `Removed` section. **No version directory was created and no version
was bumped**: `0.0.0` has never been cut — no tag exists locally or on the
remote and nothing has been published — so its log is still accumulating rather
than closed, and appending to it is not rewriting a release.

Left alone deliberately: that changelog's `Released: 2026-08-08` header. No tag
or artifact supports it, so it is inaccurate, but a release date is a version
claim and correcting one unilaterally is exactly what the versioning rule
forbids. Recorded in `repository-state.md` and raised as a finding instead.

The `PR` column above is filled in this commit rather than in task 1. Task 1's
branch sits at the bottom of the stack, so pushing to it at this point would
invalidate every branch above it; the release task already contains all of them,
so writing the numbers here rebases nothing.

The chain opened as #11 through #16 after the user gave the explicit yes both
gates require — one to open pull requests, one to merge. Each pull request
targets the branch below it and states its own position in the merge order.

## Status

**Done.** All six tasks landed. The objective in full: no `INDEX.md` remains
anywhere; every index is `.agents/index/{scope}-index.md`;
`.agents/wiki/context/repository-map.md` exists and is filled from real
discovery; `AGENTS.md` carries the bootstrap verbatim, the auto-activation
contract, the row-for-row trigger table and the canonical discovery block; both
seed memory files exist and are indexed; and no folder forbidden to a consumer
remains under `.agents/`. No file under `api/`, `common/`, `bukkit/`, or
`platforms/` was touched, and the version is unchanged.
