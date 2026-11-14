---
name: cosmetic-data-model
description: The skin and aura columns, their formats, and how they are keyed by the player.
---

# Knowledge: Cosmetic Data Model

One table, owned by this plugin and nothing else.

## `identity_equipped_cosmetics`

One row per player, keyed by `player_uuid`, holding two independent columns:

| Column | Format | Meaning |
|---|---|---|
| `skin` | Base64 profile-property texture | The head texture the player wears. |
| `aura` | system code | The aura effect the player wears. |

## Rules

* **Keyed by the player.** Since MCIdentity 5.0.0 a player has one character;
  the worn profession never changes which row is read.
* **The two columns are independent.** Saving a skin must never clear an aura,
  and vice versa. Each write upserts exactly one column.
* **Absent means "none", not "invalid".** A missing row or a null column is the
  normal state for a fresh player; render the default rather than failing.
* **The skin is a long Base64 blob.** Store it in a TEXT column, never a bounded
  VARCHAR, and never log it in full.
* **Do not validate the skin's contents.** It is an opaque texture string owned
  by the client and Mojang's session service; this plugin only carries it.
