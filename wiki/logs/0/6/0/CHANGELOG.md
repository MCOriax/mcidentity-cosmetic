# Changelog — 0.6.0

**Released:** 2026-11-14

A minor release for MCIdentity 5.0.0 profession wearing. A player has one character, keyed
by their own UUID, so skins and auras belong to the player and stay the same whichever
profession they wear.

## Changed

- `ProfessionSource` and `ActiveProfession(playerUuid, professionCode)` replace
  `IdentitySource` and `ActiveIdentity` (#44).
- `identity_equipped_cosmetics` is keyed by `player_uuid` on every backend; the central route
  keeps its path and carries the player UUID (#44).
- `MCIdentityCosmeticSetEvent#getPlayerUuid()` replaces the identity UUID (#44).
- MCIdentity 5.0.0 or newer is required (#44).

## Upgrading

No migration: start from a fresh cosmetic database, and install MCIdentity 5.0.0 first.
