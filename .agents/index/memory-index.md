---
name: memory-index
description: Index of .agents/memory/ — task records and repository state, read every session so work continues instead of restarting.
---

# Memory Index

**Scope:** `.agents/memory/`
**Parent:** [root-index](root-index.md)

Read every session, and load only the rows whose scope matches the request. Any
file added to or removed from `.agents/memory/` is reflected here in the same
commit. Memory is written freely and needs no approval — see
`agents://rules/memory-policy.md`.

## State

| File | Purpose |
|---|---|
| [`../memory/state/repository-state.md`](../memory/state/repository-state.md) | Current known state — instruction system, version and release status, what is not built, next step. |

## Tasks

| File | Purpose |
|---|---|
| [`../memory/tasks/agents-setup.md`](../memory/tasks/agents-setup.md) | Record of the AGENTS-SETUP adoption: plan, audit result, decisions, per-task entries. |
| [`../memory/tasks/claude-md-import.md`](../memory/tasks/claude-md-import.md) | Record of adding .claude/CLAUDE.md as an import of the root AGENTS.md. |
| [`../memory/tasks/duplicate-instruction-audit.md`](../memory/tasks/duplicate-instruction-audit.md) | Record of the audit that removed the instructions duplicated from the shared set. |
| [`../memory/tasks/plugin-unification.md`](../memory/tasks/plugin-unification.md) | Record of the shared release workflows, Minecraft 26.3 support, the MCAgents tools sub-project, the release-branch gate, and the 0.1.0 release — closed. |
| [`../memory/tasks/agents-config.md`](../memory/tasks/agents-config.md) | Record of the `agents` block (model and token, `global` by default) resolved against MCAgents' own settings; closed by release 0.2.0. |
| [`../memory/tasks/plugin-refactor.md`](../memory/tasks/plugin-refactor.md) | Record of the `/cosmetic` permission audit, the single-responsibility refactor, and release 0.4.0. |
| [`../memory/tasks/gradle-plugin-adoption.md`](../memory/tasks/gradle-plugin-adoption.md) | Record of moving the root build onto the shared `io.github.mcengine.build-logic` convention plugin; closes with release 0.4.1. |
| [`../memory/tasks/tool-permissions.md`](../memory/tasks/tool-permissions.md) | Record of giving every AI tool a permission node for MCAgents to filter by; closes with release 0.5.0. |
| [`../memory/tasks/profession-wearing.md`](../memory/tasks/profession-wearing.md) | Record of keying skins and auras by the player UUID for MCIdentity 5.0.0 profession wearing; closes with release 0.6.0. |
| [`../memory/tasks/softdepend-universe.md`](../memory/tasks/softdepend-universe.md) | Record of listing MCMultiverse and MCRealm under `softdepend` in every `plugin.yml`; closes with release 0.6.1. |

## Decisions

| File | Purpose |
|---|---|
| [`../memory/decisions/shared-scheduler.md`](../memory/decisions/shared-scheduler.md) | Why the add-on shares the core's scheduler types but keeps its own `Schedulers` registry. |
