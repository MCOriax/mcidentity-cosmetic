# Cosmetics

A **cosmetic** is the appearance a player has equipped: a **skin** and an
**aura**. It is not an item. Since MCIdentity 5.0.0 a player has one character,
keyed by their own UUID, so their cosmetics stay the same whichever profession
they wear.

## The two fields

| Field | Format | Meaning |
|---|---|---|
| `skin` | Base64 profile-property texture | The head texture the player wears. |
| `aura` | system code | The aura effect the player wears. |

Both are optional. A player with neither set renders the default.

## They are independent

Saving a skin never clears an aura, and saving an aura never clears a skin. Each
write updates exactly one field, so a player changing one half of their look
cannot silently lose the other.

## Keyed by the player

```text
player (UUID)  ──wears──▶  skin + aura
```

Every row is stored against the player's own UUID, and the API takes the player
UUID everywhere. Wearing another profession does not change the player's
appearance.

## About the skin value

* It is an opaque Base64 texture string owned by the client and Mojang's session
  service. This plugin carries it; it does not parse or validate its contents.
* It is long, so it is stored in a `TEXT` column rather than a bounded `VARCHAR`,
  and is never logged in full.
* An absent skin means "use the default", not "invalid".

## Profession skins are not cosmetics

The core plugin reads a list of available head textures from each profession's
YAML. That list stays in the core plugin: it is profession configuration, not
equipped state. This plugin owns only what a player is **currently wearing**.

## When a cosmetic cannot be shown

If MCIdentity reports no worn profession for a player — it has not loaded them
yet, or the core plugin is briefly unreachable — the plugin shows **nothing**
and writes nothing.
