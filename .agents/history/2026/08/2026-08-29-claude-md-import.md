---
name: 2026-08-29 CLAUDE.md Import
description: Record of adding .claude/CLAUDE.md as an import of the root AGENTS.md, and the duplicate audit run alongside it.
tags:
  - agents/history
  - area/tasks
date: 2026-08-29
---

# 2026-08-29 CLAUDE.md Import

**Date:** 2026-08-29
**Branch:** `docs/claude-md-import`
**Requested by:** the user.

## Goal

Claude Code reads `CLAUDE.md` and does not read `AGENTS.md`. Without a
`CLAUDE.md`, this repository's instructions do not reach it at all — the
auto-activation contract, the trigger table, and the whole local set stay unread.

## Objective

Claude Code loads the same instructions every other agent loads, from the same
file, with no second copy anywhere.

## What was done

`.claude/CLAUDE.md` contains one import line and a block comment. It carries no
instruction text of its own.

```
@../AGENTS.md
```

The path is relative to the importing file, so `../AGENTS.md` resolves to the
root entry point. `@AGENTS.md` would have resolved to `.claude/AGENTS.md`, which
does not exist — verified rather than assumed.

The comment explains why the file is an import rather than a copy, so the next
person to open it does not "helpfully" paste the content in.

## Why an import and not a copy

This is the same rule the shared set applies to itself: a repository consuming
the shared set never keeps its own copy of a file served there, because a copy
overrides the original by name and then goes stale silently. A pasted
`CLAUDE.md` would do exactly that to `AGENTS.md` — two instruction sources for
one repository, diverging with nothing to signal it.

## Duplicate-instruction audit

Run at the user's explicit request, per
`agents://rules/duplicate-instruction-audit.md`.

27 candidates under `.agents/` after the audit's exclusions, matched against the
27-file shared manifest by frontmatter `name`, then normalized body `sha256`,
then path. **No file shadows the shared set.** The override table in
`.agents/index/root-index.md` remains empty and correct.

The candidate count fell from 29 to 27 because the previous chain deleted two
stale `docs/` files and moved a third into `.agents/wiki/`, which the audit
excludes.

`.claude/CLAUDE.md` is not an audit candidate — it sits outside `.agents/` — but
it is the same class of risk, and it is an import precisely so it never becomes
a finding.

## Already done, not repeated

The user also asked to delete `.agents/INDEX.md`. It was already removed in
commit `f42fd2f`, merged as part of #14, when routing moved to `.agents/index/`.
No `INDEX.md` exists anywhere in the repository. Nothing was deleted for this
task.

## Status

**Done.** One branch, one pull request. The reserved record and release slots
the task workflow mandates were set aside on the user's explicit instruction to
open a single pull request; this record and the changelog entry ride inside that
one branch instead of becoming two more.
