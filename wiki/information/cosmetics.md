# Cosmetics

A **cosmetic** is the appearance a player has equipped: a **skin** and an
**aura**. It is not an item. Since MCIdentity 5.0.0 a player has one character,
keyed by their own UUID, and their cosmetics follow that UUID.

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
UUID everywhere. Nothing else the player changes alters their
appearance.

## About the skin value

* It is a Base64 head texture. It must name a skin on `textures.minecraft.net`, the only
  server the client loads skins from. Any other text is refused.
* It is long, so it is stored in a `TEXT` column rather than a bounded `VARCHAR`,
  and is never logged in full.
* An absent skin means "use the default", not "invalid".

## Profession skins are not cosmetics

The list of head textures a profession offers is profession configuration, kept by
MCIdentityProfessions. This plugin owns only what a player is **currently wearing**.

## When a cosmetic cannot be shown

If MCIdentity has no session for a player — it has not loaded them
yet, or the core plugin is briefly unreachable — the plugin shows **nothing**
and writes nothing.
