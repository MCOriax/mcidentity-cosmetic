---
name: memory-state-repository-state
description: Current known state of the MCIdentityCosmetic repository — what exists, how the shared set resolves, what is not built, and the next step.
---

# Repository State

**As of:** 2026-08-29

## What this repository is

The MCIdentityCosmetic plugin — a Gradle multi-project build shipping skins and
auras for MCIdentity identities across SpigotMC, PaperMC, and Folia from one
universal shaded jar. Group `io.github.mcoriax`, version `0.0.0`, Java toolchain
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

`project-version=0.0.0` in `gradle.properties`. **No release has ever been cut**
— there is no git tag locally or on the remote, and nothing has been published.
`wiki/logs/0/0/0/CHANGELOG.md` is therefore still accumulating rather than
closed.

Its header says `Released: 2026-08-08`, which no tag or artifact supports. That
line is a version claim, so it was left alone rather than corrected unilaterally.

## What is not built

* **No CI.** `.github/workflows/` does not exist. The gates described in
  `.agents/workflows/ci-pipeline.md` are conventions run locally, enforced by
  nothing.
* **No release automation**, and no published artifact on GitHub Packages.
* `LICENSE` now carries commercial terms; no source file carries a license
  header yet, though `.agents/compliance/license-headers.md` calls for them.

## Next obvious step

Decide whether `0.0.0` is cut as-is or the work so far rolls into a first real
version. Either is a version claim and needs explicit user approval. Adding
`.github/workflows/` so the CI gates are enforced rather than described is the
next largest gap after that.
