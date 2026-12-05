---
name: 2026-08-27 Duplicate Instruction Audit
description: Record of the duplicate-instruction audit against the lxagents-agents-base connector and the removals it produced.
tags:
  - agents/history
  - area/tasks
date: 2026-08-27
---

# 2026-08-27 Duplicate Instruction Audit

**Date:** 2026-08-27
**Branch:** `chore/duplicate-instruction`
**Requested by:** the user, explicitly — the audit never runs on its own initiative.

## What was audited

Every `.md` file under `.agents/`, excluding the exclusions the audit names:
`memory/`, `wiki/`, `index/`, any `INDEX.md`, and `rules/repository.md`. Each
candidate was matched against the shared set manifest by frontmatter `name`, then
by normalized body hash, then by path.

## Findings

Eleven files shadowed a shared file by `name`. None was byte-identical, and the
repository declared no override table, so each was a stale copy under the audit's
classification. All eleven were removed with the user's approval.

| Removed | Shadowed |
|---|---|
| `.agents/git/branching-strategy.md` | `agents://git/branching-strategy.md` |
| `.agents/git/commit-conventions.md` | `agents://git/commit-conventions.md` |
| `.agents/git/pull-request-template.md` | `agents://git/pull-request-template.md` |
| `.agents/planning/task-workflow.md` | `agents://planning/task-workflow.md` |
| `.agents/prompts/branch-and-commit.md` | `agents://prompts/branch-and-commit.md` |
| `.agents/rules/directories.md` | `agents://rules/directories.md` |
| `.agents/rules/versioning.md` | `agents://rules/versioning.md` |
| `.agents/creators/instruction-creator.md` | `agents://creators/instruction-creator.md` |
| `.agents/creators/information-creator.md` | `agents://creators/information-creator.md` |
| `.agents/creators/changelog-creator.md` | `agents://creators/changelog-creator.md` |
| `.agents/creators/index-creator.md` | `agents://creators/index-creator.md` |

The remaining twenty-nine files under `.agents/` matched nothing shared and are
genuinely local.

## What else changed

* `AGENTS.md` gained the connector bootstrap block, and every row that pointed at
  a removed file now points at its `agents://` address.
* `.agents/INDEX.md` lost the rows for the removed files; its `Git` and `Creators`
  sections are gone because every file in them was shared.
* `.agents/rules/repository.md` and `wiki/logs/INDEX.md` had their links to
  removed files re-pointed at the shared set.

## What content was given up

The local copies were older, shorter revisions of the shared files. Two carried
wording the shared set does not: a `Change Tags` section in the local branching
strategy, and this repository's example commit scopes. Neither is a rule the
shared files contradict, and neither was promoted upstream — raise them through
the discovery protocol if they are wanted back.

## Still open

The repository still routes through `INDEX.md` files rather than the
`.agents/index/{scope}-index.md` layout the shared index creator mandates. The
audit never touches an index, so this was left alone; adopting the current layout
is a job for the `agents-setup` procedure.
