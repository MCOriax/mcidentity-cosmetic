---
name: Documentation Placement
description: Which wiki page in MCIdentityCosmetic documents which surface, and the placement rules specific to this repository.
---

# Documentation Placement

A change to code or structure updates the page that describes it in the same commit.

| Change | Page to update |
|---|---|
| Cosmetic behaviour (skins, auras, the equip model) | [`../../wiki/information/cosmetics.md`](../../wiki/information/cosmetics.md) |
| Module layout, package boundaries | [`../../wiki/information/architecture.md`](../../wiki/information/architecture.md) |
| Scope, what the add-on owns versus the core plugin | [`../../wiki/information/overview.md`](../../wiki/information/overview.md) |
| Storage backends, the `identity_equipped_cosmetics` schema | [`../../wiki/reference/database.md`](../../wiki/reference/database.md) |
| `/cosmetic` subcommands, permission nodes | [`../../wiki/reference/commands.md`](../../wiki/reference/commands.md) |
| The published developer API | [`../../wiki/reference/api.md`](../../wiki/reference/api.md) |
| MCAgents AI tools | [`../../wiki/reference/ai-tools.md`](../../wiki/reference/ai-tools.md) |
| Configuration keys and environment variables | [`../../wiki/environments/env.md`](../../wiki/environments/env.md) |
| Installing, building, supported platforms | [`../../wiki/environments/installation.md`](../../wiki/environments/installation.md) |
| Runtime and dependency requirements | [`../../wiki/environments/requirements.md`](../../wiki/environments/requirements.md) |
| Running the test suite | [`../../wiki/guides/testing.md`](../../wiki/guides/testing.md) |

If a change has no page here, it needs a new page in the folder whose topic contains it,
or it is not user-facing.

## Configuration lives on one page

Configuration keys and environment variables are documented only in
`wiki/environments/env.md`. Do not add a `.env.example`, and do not repeat a key's default
anywhere else.

## The project website

A user-visible change may also need mirroring on <https://mcoriax.github.io/>, which lives
in `MCOriax/mcoriax.github.io`. Never edit that repository from a branch of this one.
