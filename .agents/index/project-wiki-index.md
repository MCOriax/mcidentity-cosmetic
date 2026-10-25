---
name: project-wiki-index
description: Index of wiki/ — the human-facing documentation for the MCIdentityCosmetic add-on, excluding the versioned logs.
---

# Project Wiki Index

**Scope:** `wiki/`, excluding `wiki/logs/`
**Parent:** [root-index](root-index.md)

Documentation a person reads. Plain markdown, no frontmatter. Any page added to
or removed from `wiki/` is reflected here in the same commit. Which page must be
updated for a given change is decided by
[`../rules/documentation-placement.md`](../rules/documentation-placement.md).

## Information

| File | Purpose |
|---|---|
| [`../../wiki/information/overview.md`](../../wiki/information/overview.md) | What the add-on is, its scope boundary, and what it owns. |
| [`../../wiki/information/cosmetics.md`](../../wiki/information/cosmetics.md) | How cosmetics work — skins, auras, and the equip model. |
| [`../../wiki/information/architecture.md`](../../wiki/information/architecture.md) | Module layout and architecture. |

## Environments

| File | Purpose |
|---|---|
| [`../../wiki/environments/installation.md`](../../wiki/environments/installation.md) | Installing and building the plugin. |
| [`../../wiki/environments/requirements.md`](../../wiki/environments/requirements.md) | What the plugin must do and what it needs to run. |
| [`../../wiki/environments/env.md`](../../wiki/environments/env.md) | Configuration keys and environment variables — the only page that carries them. |

## Reference

| File | Purpose |
|---|---|
| [`../../wiki/reference/commands.md`](../../wiki/reference/commands.md) | `/cosmetic` subcommands and their permission nodes. |
| [`../../wiki/reference/database.md`](../../wiki/reference/database.md) | Storage backends and the `identity_equipped_cosmetics` schema. |
| [`../../wiki/reference/api.md`](../../wiki/reference/api.md) | Developer API for integrating plugins. |
| [`../../wiki/reference/ai-tools.md`](../../wiki/reference/ai-tools.md) | The MCAgents AI tools, what they return, and who can use them. |

## Guides

| File | Purpose |
|---|---|
| [`../../wiki/guides/testing.md`](../../wiki/guides/testing.md) | Running the unit test suite. |

## Child Indexes

| Index | Scope | Load when |
|---|---|---|
| [`logs-index.md`](logs-index.md) | `wiki/logs/` versioned change logs | You need release history or must record a change. |
