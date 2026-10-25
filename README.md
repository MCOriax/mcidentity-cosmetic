# MCOriax Identity Cosmetic Plugin

Skins and auras for MCIdentity identities. A standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

A cosmetic is equipped appearance on an identity — a skin (a Base64 head texture)
and an aura (a system code). Swap identity and your appearance changes with it.

## Key features

- Per-identity skins and auras that survive a relog.
- Its own `/cosmetic` command and GUI.
- Owns `identity_equipped_cosmetics` and never touches a core-plugin table.
- Selectable storage: SQLite (default), MySQL, PostgreSQL, MongoDB, or the
  MCIdentity central REST server.
- Fully asynchronous persistence, cached per identity and dropped on swap.
- Optional read-only AI tools for MCAgents — see [AI Tools](wiki/reference/ai-tools.md).

## Quick start

```bash
./gradlew build                            # compile every module and run tests
./gradlew :platforms:engine:shadowJar      # build the universal shaded jar
```

Drop the resulting jar into `plugins/` alongside MCIdentity 4.0.0 or newer and
restart. The default SQLite backend needs no configuration.

## Documentation

Full documentation lives in
[`.agents/index/project-wiki-index.md`](.agents/index/project-wiki-index.md).

Start here:

- [Project Overview](wiki/information/overview.md) — what the add-on owns and
  what it deliberately leaves to the core plugin.
- [How cosmetics work](wiki/information/cosmetics.md) — skins, auras, and the
  equip model.
- [Installation](wiki/environments/installation.md) — installing and building.

The project website is <https://mcoriax.github.io/>.

## Working with agents

Agents start at [`AGENTS.md`](AGENTS.md), which routes to this repository's own
instructions and to the shared instruction set served by the `lxagents-agents-base`
MCP connector.

## License

Proprietary and commercial — copyright (c) 2026 MCOriax, all rights reserved. Use
is limited to MCOriax, to parties holding its written permission, and to buyers.
See [`LICENSE`](LICENSE).
