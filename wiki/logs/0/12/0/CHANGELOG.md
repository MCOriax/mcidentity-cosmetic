# Changelog: 0.12.0

**Released:** 2026-12-25

Fixes from a security check of the plugin. Skins and auras are checked, and a failed save is told to the player.

## Fixed

- A skin or aura was stored without a check. A skin must now be a head texture from `textures.minecraft.net`. An aura has at most 255 letters, digits and `_ . : -`.
- A save that failed was shown as done.
- Two quick changes could be stored in the wrong order.
- A chest named "Cosmetic GUI" could not be used.

## Changed

- MySQL and PostgreSQL connections are encrypted when the database can do it. The new key `ssl: true` also checks the certificate.
- The central server must have an `https` address, unless it runs on the same machine. An issued key (`mcc_...`) signs each request and is never sent.

## Upgrading

Needs MCLibs 0.8.0 and MCIdentity 7.0.0 or newer. Update them first, then replace the jar and restart.
