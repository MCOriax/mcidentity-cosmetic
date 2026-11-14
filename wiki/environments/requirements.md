# Requirements

What `MCIdentityCosmetic` must do, and what it deliberately does not.

## Purpose

`MCIdentityCosmetic` is a standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin. It adds **cosmetics**:
a cosmetic is the skin and aura a player has equipped.

The cosmetic system used to live inside the core plugin. It has been split out so
the core can focus purely on professions and stats.

## Functional requirements

| # | Requirement |
|---|---|
| R1 | A player may wear one skin and one aura. |
| R2 | Saving a skin never clears the aura, and saving an aura never clears the skin. |
| R3 | A player with no cosmetic set renders the default. |
| R4 | A player sees and edits their own cosmetics, whichever profession they wear. |

## Non-functional requirements

| # | Requirement |
|---|---|
| N1 | This plugin owns `identity_equipped_cosmetics` and touches no other plugin's tables. |
| N2 | Every row is keyed by the player UUID. |
| N3 | Persistence never blocks a game or region thread. |
| N4 | Storage is selectable: SQLite, MySQL, PostgreSQL, MongoDB, or the central server. |
| N5 | Reads fail soft to an empty result; schema initialization fails loudly. |
| N6 | Failing to resolve the worn profession shows nothing and writes nothing. |

## Out of scope

* Professions, stats, EXP, and the worn profession — all owned by the
  core MCIdentity plugin.
* Skills — owned by the separate MCIdentitySkill add-on, which stores its data on
  the item rather than in a database.
