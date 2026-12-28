# Changelog: 0.13.3

**Released:** 2026-12-28

Players are told only about the commands they may use.

## Fixed

- The server no longer prints the operator commands of MCIdentityCosmetic to every player: the usage line of `/cosmetic` only points to `/cosmetic help`, which lists what the reader may use.
- The server hides `/cosmetic` from a player who has none of its permissions.

## Upgrading

Stop the server, replace the jar and start it. Permissions you set stay as they are. Update MCLibs to 0.13.1 too, which answers `help` for commands that have no help of their own.
