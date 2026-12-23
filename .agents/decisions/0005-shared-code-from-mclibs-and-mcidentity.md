---
name: 0005 Shared Code from MCLibs and MCIdentity
description: MCIdentityCosmetic takes scheduling, messages and the agent contract from the MCLibs server plugin and the storage helpers from MCIdentity 6.0.0 instead of carrying copies.
tags:
  - agents/decision
date: 2026-12-22
status: accepted
related:
  - "[[hard-dependencies]]"
  - "[[mcidentity-integration]]"
  - "[[0001-share-the-core-scheduler-types]]"
---

# 0005 Shared Code from MCLibs and MCIdentity

## Context

The plugin carried its own Folia scheduler, scheduler registry, chat messages, `agents` settings reader and a reflective copy of the MCAgents tool interface, and it copied the core's database settings reader and connection retry. MCLibs 0.1.0 and MCIdentity 6.0.0 publish all of them.

## Decision

Depend on the MCLibs and MCIdentity plugins at runtime (`depend` in `plugin.yml`) and compile against their published libraries as `compileOnly`. Never copy or shade a class of either. This supersedes [[0001-share-the-core-scheduler-types]].

## Consequences

- The server needs MCLibs 0.1.0 or newer and MCIdentity 6.0.0 or newer. MCAgents must be 7.0.0 or newer for the AI tool and the `global` agent settings.
- One plugin class, `MCIdentityCosmeticPlugin` in `bukkit`, runs on every server. It names no MCIdentity type in a field, signature or supertype, so on an older core it still loads and disables itself with a readable message.
- `platforms/engine` holds resources only.
- A build resolves both libraries from GitHub Packages and needs `GITHUB_ACTOR` and `GITHUB_TOKEN`.

## Evidence

- `build.gradle`, `bukkit/build.gradle`, `platforms/engine/src/main/resources/plugin.yml`, [[2026-12-22-optimize-plugin]]
