# Changelog — 0.8.0

**Released:** 2026-12-24

One class now holds the whole API of MCIdentityCosmetic. It requires MCIdentity 7.0.0.
Commands, permissions, settings and stored data did not change.

## Added

- `MCIdentityCosmeticProvider` in Bukkit's services manager, with `getCosmetics`, `saveSkin`
  and `saveAura`.
- Skills under `skills/` that show other plugins how to read, set and guard cosmetics and how
  to draw an aura.

## Changed

- MCIdentityCosmetic needs MCIdentity 7.0.0 or newer. On an older one it logs one message and
  disables itself.
- The three functions throw `NullPointerException` for a null player UUID.
- `IMCIdentityCosmeticDB` declares the three storage operations itself.

## Removed

- The `CosmeticProvider` interface.
- `MCIdentityCosmeticProvider.instance`.

## Upgrading

1. Install MCIdentity 7.0.0 or newer.
2. Replace the MCIdentityCosmetic jar and restart. Stored data is unchanged.
3. A plugin that used `CosmeticProvider` or `MCIdentityCosmeticProvider.instance` must load
   `MCIdentityCosmeticProvider` from the services manager and be rebuilt.
