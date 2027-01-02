# Commands & Permissions

All commands live under `/cosmetic`. Each subcommand checks its own node before it
does anything; a sender who lacks it is told so and nothing runs. Tab completion and
the `/cosmetic help` text only offer what the sender may run.

## Commands

| Command | Description | Permission | Default |
|---|---|---|---|
| `/cosmetic` | Open the Cosmetic GUI with your skin and aura. | `mcoriax.mcidentity.cosmetic.command.use` | everyone |
| `/cosmetic info` | Show the skin and aura you wear. | `mcoriax.mcidentity.cosmetic.command.info` | everyone |
| `/cosmetic skin <texture_base64\|clear>` | Set or clear your skin. Only a head texture of Mojang is accepted. | `mcoriax.mcidentity.cosmetic.command.skin` | `op` |
| `/cosmetic aura <code\|clear>` | Set or clear your aura. A code has at most 255 letters, digits, `_`, `.`, `:` and `-`. | `mcoriax.mcidentity.cosmetic.command.aura` | `op` |
| `/cosmetic info <player>` | Show what an online player wears. | `mcoriax.mcidentity.cosmetic.command.info.others` | `op` |
| `/cosmetic skin <texture_base64\|clear> <player>` | Set or clear the skin of an online player. The console can use it. | `mcoriax.mcidentity.cosmetic.command.skin.others` and `.skin` | `op` |
| `/cosmetic aura <code\|clear> <player>` | Set or clear the aura of an online player. The console can use it. | `mcoriax.mcidentity.cosmetic.command.aura.others` and `.aura` | `op` |
| `/cosmetic version check` | Checks for a newer version, see [Version check](#version-check). | `mcoriax.mcidentity.cosmetic.command.version` | `op` |

The Cosmetic GUI is display-only: it never changes a cosmetic. Clicking the skin or
aura slot points at the matching command only when you hold that command's node.

## Ask the AI

| Command | Permission | What it does |
| --- | --- | --- |
| `/cosmetic ask <text>` | `mcoriax.mcidentity.cosmetic.command.ask` | Asks the AI one question or gives it one task. |
| `/cosmetic chat [text]` | `mcoriax.mcidentity.cosmetic.command.chat` | Starts a conversation. Write in the chat, and type `exit` to end it. |

These need MCAgents and MCAgentsChat. The AI gets only the tools of this plugin that you may use yourself, so an answer
costs few tokens. It asks before it changes something, as your `/agents mode` says. Wait for an answer before you send
the next message. Everyone has both permissions.
Changing settings also needs `mcoriax.mcidentity.cosmetic.command.settings`, which operators have.

## Chat alerts

MCIdentityCosmetic tells players in the chat what happened to them. Each alert is a setting that you can turn off, with
`/mclibs settings set MCIdentityCosmetic alerts.<name> false` or by asking the AI. It counts at once.

| Setting | The player is told |
| --- | --- |
| `alerts.cosmetic_changed` | An operator or a reward changed their skin or aura. |

## Event and audit log

MCIdentityCosmetic writes what happens to the log of MCLibs. `/cosmetic log events` shows it, and `/cosmetic log audit` shows who changed what.
Both need `mcoriax.mcidentity.cosmetic.command.log`, which operators have. Whoever has it can also ask the AI, with `/cosmetic ask`.

| Entry | Log | What it says |
| --- | --- | --- |
| `skin.changed` | event | A player put a skin on. The texture itself is not written. |
| `skin.removed` | event | A player took the skin off. |
| `aura.changed` | event | A player put an aura on, and which one. |
| `aura.removed` | event | A player took the aura off. |

Every use of a command, every menu a player opens, every use of an AI tool, each changed setting, failed and slow
database calls, warnings, the start and the stop are written too. The log never holds chat, passwords, tokens, keys,
addresses, coordinates or items. [The log of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/logs.md)
explains the filters and how long entries are kept.

## Permissions

| Node | Default | Grants |
|---|---|---|
| `mcoriax.mcidentity.cosmetic.*` | `op` | Every node below |
| `mcoriax.mcidentity.cosmetic.admin` | `op` | The operator commands and AI tools |
| `mcoriax.mcidentity.cosmetic.command.use` | `true` | `/cosmetic` |
| `mcoriax.mcidentity.cosmetic.command.info` | `true` | `/cosmetic info` |
| `mcoriax.mcidentity.cosmetic.command.skin` | `op` | `/cosmetic skin` |
| `mcoriax.mcidentity.cosmetic.command.aura` | `op` | `/cosmetic aura` |
| `mcoriax.mcidentity.cosmetic.command.version` | `op` | `/cosmetic version check` |
| `mcoriax.mcidentity.cosmetic.command.info.others` | `op` | `/cosmetic info <player>` |
| `mcoriax.mcidentity.cosmetic.command.skin.others` | `op` | `/cosmetic skin` for another player |
| `mcoriax.mcidentity.cosmetic.command.aura.others` | `op` | `/cosmetic aura` for another player |
| `mcidentitycosmetic.admin` | `op` | Older name for `command.skin` and `command.aura`, still honoured so older permission setups keep working |

## Requires a loaded player

`/cosmetic` acts on your own cosmetics, or on a named player's, keyed by the player UUID. Until MCIdentity
has loaded your character (it does when you join), the command says so and does nothing.

## Version check

`/cosmetic version check` compares the running version with the newest `v{version}` tag of
[MCOriax/mcidentity-cosmetic](https://github.com/MCOriax/mcidentity-cosmetic) and tells you the result. The plugin does the same
once after every server start, and writes the result to the server log. A `/reload` does not
repeat it. The command needs `mcoriax.mcidentity.cosmetic.command.version`, which operators have by default.

The repository is public, so the check needs no token.
