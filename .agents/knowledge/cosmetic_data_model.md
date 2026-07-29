---
name: cosmetic-data-model
description: The skin and aura columns, their formats, and how they are keyed by identity.
---

# Knowledge: Cosmetic Data Model

One table, owned by this plugin and nothing else.

## `identity_equipped_cosmetics`

One row per identity, keyed by `identity_uuid`, holding two independent columns:

| Column | Format | Meaning |
|---|---|---|
| `skin` | Base64 profile-property texture | The head texture the identity wears. |
| `aura` | system code | The aura effect the identity wears. |

## Rules

* **Keyed by identity, never by player.** A player wearing a different identity
  has a different appearance. Writing a row against a player UUID is a bug.
* **The two columns are independent.** Saving a skin must never clear an aura,
  and vice versa. Each write upserts exactly one column.
* **Absent means "none", not "invalid".** A missing row or a null column is the
  normal state for a fresh identity; render the default rather than failing.
* **The skin is a long Base64 blob.** Store it in a TEXT column, never a bounded
  VARCHAR, and never log it in full.
* **Do not validate the skin's contents.** It is an opaque texture string owned
  by the client and Mojang's session service; this plugin only carries it.
