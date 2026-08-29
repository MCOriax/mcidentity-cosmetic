---
name: documentation-placement
description: Which wiki page documents which surface of this add-on, where configuration keys live, and what mirrors out to the project website.
---

# Documentation Placement

This file is the local half of `agents://rules/change-propagation.md`. The shared
rule says a change to code or structure updates the documentation describing it in
the same commit; this file says **which page** that is in this repository, and names
the two placement rules that are ours alone.

## Which page documents which surface

| Change | Page to update |
|---|---|
| Cosmetic behaviour — skins, auras, the equip model | [`../../wiki/information/cosmetics.md`](../../wiki/information/cosmetics.md) |
| Module layout, package boundaries | [`../../wiki/information/architecture.md`](../../wiki/information/architecture.md) |
| Scope — what the add-on owns versus the core plugin | [`../../wiki/information/overview.md`](../../wiki/information/overview.md) |
| Storage backends, the `identity_equipped_cosmetics` schema | [`../../wiki/reference/database.md`](../../wiki/reference/database.md) |
| `/cosmetic` subcommands, permission nodes | [`../../wiki/reference/commands.md`](../../wiki/reference/commands.md) |
| The published developer API | [`../../wiki/reference/api.md`](../../wiki/reference/api.md) |
| Configuration keys and environment variables | [`../../wiki/environments/env.md`](../../wiki/environments/env.md) |
| Installing, building, supported platforms | [`../../wiki/environments/installation.md`](../../wiki/environments/installation.md) |
| Runtime and dependency requirements | [`../../wiki/environments/requirements.md`](../../wiki/environments/requirements.md) |
| Running the test suite | [`../../wiki/guides/testing.md`](../../wiki/guides/testing.md) |

If a change has no page in this table, it either needs a new page in the folder
whose topic contains it, or it is not user-facing. Do not stretch an unrelated page
to cover it.

## Configuration lives on one page

Configuration keys and environment variables are documented **only** in
`wiki/environments/env.md`. Do not add a `.env.example`, and do not repeat a key's
default anywhere else — a default written twice is a default that will disagree with
itself.

## Mirroring to the project website

When a change is user-visible on <https://mcoriax.github.io/>, it is mirrored in
`mcoriax/mcoriax.github.io` — but only from that repository's own branch, under its
own agent instructions. Never edit the website repository from a branch of this one.
