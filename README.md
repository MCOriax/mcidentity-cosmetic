# MCOriax Identity Cosmetic Plugin

Skins and auras for MCIdentity players. A standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

A cosmetic is equipped appearance on a player — a skin (a Base64 head texture)
and an aura (a system code). It belongs to the player, and needs no other add-on.

## Key features

- Per-player skins and auras that survive a relog.
- Its own `/cosmetic` command and GUI.
- Owns `identity_equipped_cosmetics` and never touches a core-plugin table.
- Selectable storage: SQLite (default), MySQL, PostgreSQL, MongoDB, or the
  MCIdentity central REST server.
- Fully asynchronous persistence.
- One API class for other plugins, `MCIdentityCosmeticProvider` — see
  [Developer API](wiki/reference/api.md).
- Optional read-only AI tools for MCAgents — see [AI Tools](wiki/reference/ai-tools.md).

## Quick start

```bash
./gradlew build                            # compile every module and run tests
./gradlew :bukkit:shadowJar      # build the universal shaded jar
```

Drop the resulting jar into `plugins/` alongside MCLibs 0.15.0 and MCIdentity
10.0.0 or newer and restart the server. The default SQLite backend needs
no configuration.

## Ask the AI

`/cosmetic ask <text>` asks the AI one question, and `/cosmetic chat` starts a conversation. The AI gets only the tools of MCIdentityCosmetic that you
may use, so an answer costs few tokens. Operators can change settings this way too. It needs MCAgents and MCAgentsChat. See
[Ask the AI](wiki/reference/commands.md#ask-the-ai) and [the settings](wiki/environments/env.md).

## Documentation

Full documentation lives in [`wiki/`](wiki/information/overview.md). Start here:

- [Project Overview](wiki/information/overview.md) — what the add-on owns and
  what it deliberately leaves to the core plugin.
- [How cosmetics work](wiki/information/cosmetics.md) — skins, auras, and the
  equip model.
- [Installation](wiki/environments/installation.md) — installing and building.

The project website is <https://mcengine.github.io/mcoriax/mcidentity-cosmetic/>.

## Skills

[`skills/`](skills/) holds one self-contained guide for each job another plugin has with this
one: reading and setting cosmetics, refusing a change and drawing an aura.

## Working with agents

Agents start at [`AGENTS.md`](AGENTS.md), which routes to this repository's own
instructions.

## License

MCIdentityCosmetic is open core. You may use, change and sell it under the
[MCOriax Open Core License](LICENSE), which is the MIT License with one added condition: if
you build on it, fork it, distribute it or sell it, say where the original comes from and
link to <https://github.com/MCOriax/mcidentity-cosmetic>.
[Read what this means](https://mcengine.github.io/license/).
