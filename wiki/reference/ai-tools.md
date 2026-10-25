# AI Tools (MCAgents)

When the [MCAgents](https://github.com/MCPaimon/mcagents) plugin is installed,
MCIdentityCosmetic offers it an AI tool, so a player can ask the in-game AI what
their active identity is wearing.

## MCAgents is optional

* MCAgents is a `softdepend`, never a `depend`. Without it the plugin runs exactly
  as before and logs one line saying the tools are not offered.
* With it, MCAgents enables first and the tools are registered when this plugin
  enables. If the installed MCAgents is incompatible, one warning is logged and
  the plugin carries on without the tools.
* The tools are listed under the MCAgents category `cosmetics`, which is created
  if it does not exist yet.

## Tools

| Tool | Arguments | Returns |
|---|---|---|
| `get_my_cosmetics` | none | The profession of the caller's active identity, whether a skin is equipped, and the aura code it wears (or `none`). |

The skin is reported only as *equipped* or *none*. Its value is an opaque texture
blob, so it is never sent to the AI.

## Who can use them

* **Normal players.** No operator status or permission node is needed, because
  the tool is read-only and only reports the caller's own data.
* The caller must be an in-game player who is online. A call from the console, the
  server, or any account that cannot be matched to an online player gets
  `Error: ... only available to an in-game player.`
* The answer is about the identity the player is wearing **at the moment they
  ask**, the same rule as `/cosmetic info`. A player wearing no identity gets an
  error instead of a player-wide fallback.
* There are no tools that change a skin or an aura.
