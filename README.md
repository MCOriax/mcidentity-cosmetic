# MCOriax Identity Cosmetic Plugin

Skins and auras for MCIdentity players. A standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

A cosmetic is equipped appearance on a player — a skin (a Base64 head texture)
and an aura (a system code). It stays the same whichever profession you wear.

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
./gradlew :platforms:engine:shadowJar      # build the universal shaded jar
```

Drop the resulting jar into `plugins/` alongside MCLibs 0.1.0 and MCIdentity
7.0.0 or newer, start the server once, set `enable: true` in
`plugins/MCIdentityCosmetic/config.yml` and restart. The default SQLite backend needs
no configuration.

## Documentation

Full documentation lives in [`wiki/`](wiki/information/overview.md). Start here:

- [Project Overview](wiki/information/overview.md) — what the add-on owns and
  what it deliberately leaves to the core plugin.
- [How cosmetics work](wiki/information/cosmetics.md) — skins, auras, and the
  equip model.
- [Installation](wiki/environments/installation.md) — installing and building.

The project website is <https://mcoriax.github.io/>.

## Skills

[`skills/`](skills/) holds one self-contained guide for each job another plugin has with this
one: reading and setting cosmetics, refusing a change and drawing an aura.

## Working with agents

Agents start at [`AGENTS.md`](AGENTS.md), which routes to this repository's own
instructions.

## License

Proprietary and commercial — copyright (c) 2026 MCOriax, all rights reserved. Use
is limited to MCOriax, to parties holding its written permission, and to buyers.
See [`LICENSE`](LICENSE).
