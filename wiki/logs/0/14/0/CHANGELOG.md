# Changelog: 0.14.0

**Released:** 2026-12-28

MCIdentityCosmetic keeps an event log and an audit log.

## Added

- `/cosmetic log events` shows what happened, and `/cosmetic log audit` who changed what, with filters for the player, the type, the severity, the time and the server. Both need `mcoriax.mcidentity.cosmetic.command.log`, which operators have. Whoever has it can also ask the AI, with `/cosmetic ask`.
- Entries of MCIdentityCosmetic itself:
  - `skin.changed`: A player put a skin on. The texture itself is not written.
  - `skin.removed`: A player took the skin off.
  - `aura.changed`: A player put an aura on, and which one.
  - `aura.removed`: A player took the aura off.
- Every use of a command, every menu, every use of an AI tool, each changed setting, failed and slow database calls, warnings, the start and the stop are recorded too.

The log never holds chat, passwords, tokens, keys, addresses, coordinates or items.

## Upgrading

Stop the server, update MCLibs to 0.14.0 or newer, replace the jar and start the server. Permissions you set stay as they are. With `database.type: central` in MCLibs, the central server needs 1.8.0 or newer.
