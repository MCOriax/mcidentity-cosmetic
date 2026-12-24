# Changelog — 0.9.0

**Released:** 2026-12-24

MCIdentityCosmetic supports Minecraft 26.4 and needs MCLibs 0.4.0.

## Changed

- MCIdentityCosmetic is built and tested against the Minecraft 26.4 API. The same jar still runs on 26.3. Folia
  has no 26.4 version yet.
- Every library is at its newest release, which removes versions with known vulnerabilities.
- MCLibs now downloads the database drivers for every plugin, so MCIdentityCosmetic no longer downloads its own.

## Upgrading

Update MCLibs to 0.4.0 or newer together with MCIdentityCosmetic, then restart. Data, commands, permissions and
config did not change.
