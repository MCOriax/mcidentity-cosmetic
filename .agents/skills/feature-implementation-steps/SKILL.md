---
name: feature-implementation-steps
description: Build a feature in MCIdentityCosmetic bottom-up through api, common, tools and bukkit. Use for any change that adds behaviour.
metadata:
  tags: agents/skill area/features
  related: "module-isolation documentation-placement"
  updated: "2026-12-26"
---

# Implement a Feature

Adds behaviour layer by layer, so each layer is testable before the next depends on it.

## When to Use

- A change adds or alters behaviour in any module.

## Steps

1. Confirm it belongs here and not in MCIdentity, and that a config setting would not do.
2. `api`: the model and the storage contract. Pure Java, as are `common` and `tools`.
3. `common`: the backends (all of them), and one delegating function in `MCIdentityCosmeticProvider` for anything a command or another plugin needs. Touch only `identity_equipped_cosmetics`, keyed by player UUID.
4. `bukkit`: GUI, listeners, events and one `CosmeticSubcommand` per subcommand with its own permission node. Never block a game thread: go back with the MCLibs `PlatformScheduler#runForEntity`.
5. `bukkit/src/main/resources`: only for a `plugin.yml` entry; a setting goes in `DefaultSettings`.
6. In the same commit, update the wiki page: `wiki/information/cosmetics.md` (behaviour), `wiki/reference/` (`commands.md`, `api.md`, `database.md`, `ai-tools.md`) or `wiki/environments/env.md` (config keys, only there). A provider change also updates `skills/`.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN` (read:packages), because MCLibs and MCIdentity come from GitHub Packages.
