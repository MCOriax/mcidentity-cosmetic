---
name: memory-state-repository-state
description: Current known state of the MCIdentityCosmetic repository — what exists, how the shared set resolves, what is not built, and the next step.
---

# Repository State

**As of:** 2026-10-30

## What this repository is

The MCIdentityCosmetic plugin — a Gradle multi-project build shipping skins and
auras for MCIdentity identities across SpigotMC, PaperMC, and Folia from one
universal shaded jar. Group `io.github.mcoriax`, version `0.4.0`, Java toolchain
25.

Layout, commands, entry points and build gotchas are in
[`../../wiki/context/repository-map.md`](../../wiki/context/repository-map.md); this
file records state, not structure.

## Instruction system

**Mode B — consuming repository.** The shared set is served over the
`lxagents-agents-base` MCP connector and addressed as `agents://…`. Nothing
shared is vendored here, and the override table in
[`../../index/root-index.md`](../../index/root-index.md) is empty: this repository
consumes the shared set unchanged.

Adopted onto the current architecture on 2026-08-29:

* Routing is centralized in `.agents/index/` — six indexes, no `INDEX.md`
  anywhere.
* `AGENTS.md` carries the connector bootstrap, the auto-activation contract, and
  a trigger table mirroring the shared one plus 24 local rows.
* `.agents/wiki/` exists with `context/` and `sop/`.
* `.agents/` carries no `git/`, `planning/`, `prompts/`, `creators/`, or `docs/`
  folder — every one of those is served by the connector.

Two audits have run, both at the user's explicit request. The first removed
eleven files that shadowed the shared set; the second found none remaining.

## Version and release

`project-version=0.4.0` in `gradle.properties`, cut on 2026-10-30 by the
`release/0.4.0` branch with the owner's approval; `wiki/logs/0/4/0/CHANGELOG.md`
logs it. Before 0.1.0, `0.0.0` was never tagged or published.

* 2026-10-25: release 0.1.0 merged and tagged `v0.1.0`.
* 2026-10-25: release 0.2.0 prepared (the `agents` block) — its merge runs Publish
  (tag `v0.2.0`) and Release.
* 2026-10-26: release 0.3.0 (per-modality `agents` block).
* 2026-10-30: release 0.4.0 prepared — each `/cosmetic` subcommand enforces its own
  node, and the hot-spot classes are split; its merge runs Publish (tag `v0.4.0`)
  and Release.

Its header says `Released: 2026-08-08`, which no tag or artifact supports. That
line is a version claim, so it was left alone rather than corrected unilaterally.

## What is not built

* **No CI build gate.** `.github/workflows/` holds only `publish.yml` and
  `release.yml`, which run after a `release/{version}` pull request merges; the
  gates in `.agents/workflows/ci-pipeline.md` are still run locally.
* `LICENSE` now carries commercial terms; no source file carries a license
  header yet, though `.agents/compliance/license-headers.md` calls for them.

## Next obvious step

Confirm Publish tagged `v0.4.0` and Release attached the engine jar. After that, a pull-request build workflow so the CI gates are
enforced rather than described is the largest gap.
