# AI Tools (MCAgents)

When [MCAgents](https://github.com/MCPaimon/mcagents) 9.0.0 or newer is installed,
MCIdentityCosmetic offers it an AI tool, so a player can ask the in-game AI what
they are wearing.

## MCAgents is optional

* MCAgents is a `softdepend`, never a `depend`. Without it the plugin runs exactly
  as before and logs one line saying the tools are not offered.
* With it, MCAgents enables first and the tools are registered when this plugin
  enables. An older MCAgents counts as not installed.
* The tools are listed under the MCAgents category `cosmetics`, which is created
  if it does not exist yet.

## Tools

| Tool | Arguments | Returns |
|---|---|---|
| `get_my_cosmetics` | none | Whether a skin is equipped, and the aura code they wear (or `none`). |

The skin is reported only as *equipped* or *none*. Its value is an opaque texture
blob, so it is never sent to the AI.

## Who can use them

* **Normal players** for `get_my_cosmetics`. No operator status is needed, because
  the tool is read-only and only reports the caller's own data.
* Its caller must be an in-game player who is online. A call from the console, the
  server, or any account that cannot be matched to an online player gets
  `Error: ... only available to an in-game player.`
* The answer is about the calling player's own cosmetics, the same rule as
  `/cosmetic info`. A player MCIdentity has not loaded yet gets an
  error.
* The operator tools below are the only ones that name another player.

## Operator tools

| Tool | Arguments | Does |
|---|---|---|
| `set_skin` | `player`, `value` | Sets the skin of an online player, or clears it with `clear`. |
| `set_aura` | `player`, `value` | Sets the aura of an online player, or clears it with `clear`. |
| `get_player_cosmetics` | `player`, a name or a UUID, also offline | Reports what the player wears. |

The node of each is `mcoriax.mcidentity.cosmetic.tool.<name>`, default `op`. The two `set_` tools wait for a
confirmation and are in the `reward` category, so another plugin can give a skin or an aura as a reward.

## Permissions

Every tool has a permission node. MCAgents only offers a player the tools they are OP
for or hold the node of, so nobody spends tokens on a tool they cannot use, and it checks
the node again when the tool runs. The server caller is never restricted.

| Tool | Node | Default |
|---|---|---|
| `get_my_cosmetics` | `mcoriax.mcidentity.cosmetic.tool.get_my_cosmetics` | `true` |

`mcoriax.mcidentity.cosmetic.tool.*` grants every tool with a `true` default; deny one node to hide that tool from a player.
