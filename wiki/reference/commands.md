# Commands & Permissions

All commands live under `/cosmetic`.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/cosmetic` | Open the Cosmetic GUI for the identity you are currently wearing. | none |

## Permissions

| Node | Default | Grants |
|---|---|---|
| `mcidentitycosmetic.admin` | `op` | Administrative cosmetic commands |

## Requires an active identity

`/cosmetic` acts on the identity you are wearing right now. With no active identity
the command reports that and does nothing — it never falls back to a player-wide
view, because cosmetics do not belong to players.
