# System Architecture

## Module layout

The build is a Gradle multi project. Pure Java modules never import a platform
type; platform code lives in `bukkit` and the `platforms:*` entry points. All
packages sit under `io.github.mcoriax.mcidentitycosmetic`.

| Module | Role |
|---|---|
| `api` | Pure Java contracts: the cosmetic model and the persistence interface. |
| `common` | Pure Java logic and the storage backends. |
| `bukkit` | Shared Bukkit core: the Cosmetic GUI, listeners, one handler per `/cosmetic` subcommand, the storage bootstrap, and the scheduler registry. |
| `tools` | Pure Java MCAgents AI tools and the reflective adapter that binds them to MCAgents; see [AI Tools](../reference/ai-tools.md). |
| `platforms:spigotmc` | SpigotMC entry point. |
| `platforms:papermc` | PaperMC entry point. |
| `platforms:foliamc` | Folia entry point and its region-aware scheduler. |
| `platforms:engine` | Universal entry point; detects the server at enable time and bundles the other three. The only distributed jar. |

## Storage architecture

This plugin **owns its own database**. That is a deliberate contrast with the
skill add-on, which is storage free:

* A skill *is* an item you hold, so the item can carry it.
* A cosmetic is the skin and aura equipped on an identity. Equipped state has to survive a relog and follow the identity, which
  an item cannot do.

It creates and owns `identity_equipped_cosmetics`, selected with `database.type` in `config.yml`
across SQLite, MySQL, PostgreSQL, MongoDB, and the central REST server.

```text
   bukkit (GUI, commands, listeners)
        │
        ▼
   provider facade  ──▶  SQLite | MySQL | PostgreSQL | MongoDB | central server
        │
        ▼
   identity_equipped_cosmetics
```

## Identity scoping

Every row is keyed by the **identity** UUID it belongs to, never the player UUID.
A player wearing a different identity sees different cosmetics. This is the single
most important invariant in the plugin, and the reason the API takes an identity
UUID everywhere.

## Integration boundary

```text
  MCIdentity ──(which identity is this player wearing?)──▶ MCIdentityCosmetic
   identity, stats,                                        cosmetics, keyed by
   sessions                                                that identity
```

MCIdentity is a **hard dependency**, verified at enable time. From it this plugin
reads exactly one thing: the player's active identity. It never reads or writes a
core table.

## Threading

`bukkit` targets the plain spigot-api and schedules through the
`PlatformScheduler` abstraction, which the core plugin supplies. Spigot and Paper
share the core's classic Bukkit scheduler; Folia uses a region-aware
implementation from this plugin. Database work runs on the
plugin's own executor and hops back onto the owning thread before touching a
player.
