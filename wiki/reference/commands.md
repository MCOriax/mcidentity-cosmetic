# Commands & Permissions

All commands live under `/cosmetic`. Each subcommand checks its own node before it
does anything; a sender who lacks it is told so and nothing runs. Tab completion and
the `/cosmetic help` text only offer what the sender may run.

## Commands

| Command | Description | Permission | Default |
|---|---|---|---|
| `/cosmetic` | Open the Cosmetic GUI for the identity you are currently wearing. | `mcoriax.mcidentity.cosmetic.command.use` | everyone |
| `/cosmetic info` | Show the skin and aura your active identity wears. | `mcoriax.mcidentity.cosmetic.command.info` | everyone |
| `/cosmetic skin <texture_base64\|clear>` | Set or clear your active identity's skin. | `mcoriax.mcidentity.cosmetic.command.skin` | `op` |
| `/cosmetic aura <code\|clear>` | Set or clear your active identity's aura. | `mcoriax.mcidentity.cosmetic.command.aura` | `op` |

The Cosmetic GUI is display-only: it never changes a cosmetic. Clicking the skin or
aura slot points at the matching command only when you hold that command's node.

## Permissions

| Node | Default | Grants |
|---|---|---|
| `mcoriax.mcidentity.cosmetic.*` | `op` | Every node below |
| `mcoriax.mcidentity.cosmetic.admin` | `op` | `command.skin` and `command.aura` |
| `mcoriax.mcidentity.cosmetic.command.use` | `true` | `/cosmetic` |
| `mcoriax.mcidentity.cosmetic.command.info` | `true` | `/cosmetic info` |
| `mcoriax.mcidentity.cosmetic.command.skin` | `op` | `/cosmetic skin` |
| `mcoriax.mcidentity.cosmetic.command.aura` | `op` | `/cosmetic aura` |
| `mcidentitycosmetic.admin` | `op` | Legacy alias of `mcoriax.mcidentity.cosmetic.admin`, still honoured so older permission setups keep working |

## Requires an active identity

`/cosmetic` acts on the identity you are wearing right now. With no active identity
the command reports that and does nothing — it never falls back to a player-wide
view, because cosmetics do not belong to players.
