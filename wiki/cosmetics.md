# Cosmetics

A **cosmetic** is the appearance equipped on an identity: a **skin** and an
**aura**. It is not an item and not a player property: swap identity and your
appearance changes with it.

## The two fields

| Field | Format | Meaning |
|---|---|---|
| `skin` | Base64 profile-property texture | The head texture the identity wears. |
| `aura` | system code | The aura effect the identity wears. |

Both are optional. An identity with neither set renders the default for its
profession.

## They are independent

Saving a skin never clears an aura, and saving an aura never clears a skin. Each
write updates exactly one field, so a player changing one half of their look
cannot silently lose the other.

## Keyed by identity, never by player

This is the invariant the whole plugin is built around:

```text
player  ──wears──▶  identity  ──wears──▶  skin + aura
```

A player wearing a different identity has a different appearance. Nothing in this
plugin is stored against a player UUID, and the API takes an identity UUID
everywhere precisely so that mistake cannot be made quietly.

The consequence worth stating plainly: **there is no "this player's skin"**.
There is only "this identity's skin", and which identity that is depends on what
the player is wearing at the moment you ask.

## About the skin value

* It is an opaque Base64 texture string owned by the client and Mojang's session
  service. This plugin carries it; it does not parse or validate its contents.
* It is long, so it is stored in a `TEXT` column rather than a bounded `VARCHAR`,
  and is never logged in full.
* An absent skin means "use the default", not "invalid".

## Profession skins are not cosmetics

The core plugin reads a list of available head textures from each profession's
YAML and uses them when an identity item is created. That list stays in the core
plugin: it is profession configuration, not equipped state. This plugin owns only
what an identity is **currently wearing**.

## When a cosmetic cannot be shown

If the plugin cannot resolve which identity a player is wearing — they are
between identity swaps, or the core plugin is briefly unreachable — it shows
**nothing**. It never falls back to a player-wide lookup, because that would
apply one identity's appearance while the player is wearing another.
