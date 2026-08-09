# Project Overview

[← Back to README](../../README.md)

## Project identity

| | |
|---|---|
| **Platform** | [github.com](https://github.com) |
| **Organization** | [MCOriax](https://github.com/MCOriax) |
| **Repository** | [mcidentity-cosmetic](https://github.com/MCOriax/mcidentity-cosmetic) |
| **Website** | [mcoriax.github.io](https://mcoriax.github.io/) |

Skins and auras for MCIdentity identities. A standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

## What the plugin does

**MCIdentityCosmetic** owns everything about **cosmetics**: the skin and the aura
equipped on an identity, and the GUI players use to change them.

A cosmetic is **equipped appearance on an identity** — a skin (a Base64 head
texture) and an aura (a system code). Swap identity and your appearance changes
with it.

## Scope boundary

The core `MCIdentity` plugin keeps identity, stats, and session management. This
add-on owns cosmetics and nothing else: it reads which identity a player is
currently wearing, and stores its own data against that identity's UUID.

## Storage ownership

Unlike the [skill add-on](https://github.com/MCOriax/mcidentity-skill), which
stores everything on the item, cosmetics are **equipped state on an identity** and
must survive a relog. This plugin therefore owns its own storage, selected with
`database.type` in `config.yml`:

* **SQLite** (default) — a zero-configuration local file; works out of the box.
* **MySQL** / MariaDB, **PostgreSQL**, **MongoDB** — for networks with an
  existing deployment.
* **Central server** — the MCIdentity central REST server, sharing one
  authenticated API across a whole network.

It creates and owns `identity_equipped_cosmetics` (the skin and aura per
identity). It never reads or writes a table belonging to the core plugin.

## Where to go next

| Page | For |
|---|---|
| [How cosmetics work](cosmetics.md) | Skins, auras, and the equip model. |
| [System Architecture](architecture.md) | Module layout and dependency rules. |
| [Requirements](../environments/requirements.md) | What is needed to build and run. |
| [Installation](../environments/installation.md) | Installing and building. |
