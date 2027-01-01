# System Architecture

## Module layout

The build is a Gradle multi project. Pure Java modules never import a platform
type; platform code lives in `bukkit`. All
packages sit under `io.github.mcoriax.mcidentitycosmetic`.

| Module | Role |
|---|---|
| `api` | Pure Java contracts: the cosmetic model and the persistence interface. |
| `common` | `MCIdentityCosmeticProvider`, the API, and the storage backends. |
| `bukkit` | The plugin on every server: the plugin class, the Cosmetic GUI, listeners, one handler per `/cosmetic` subcommand and the storage start-up. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |
| `tools` | The AI tool, in pure Java on the MCLibs agent contract; see [AI Tools](../reference/ai-tools.md). |

## Storage architecture

This plugin **owns its own database**. That is a deliberate contrast with the
[MCIdentitySkills](https://github.com/MCOriax/mcidentity-skills) add-on, where the item
carries the skill:

* A skill *is* an item you hold, so the item can carry it.
* A cosmetic is the skin and aura a player has equipped. Equipped state has to survive a relog and follow the player, which
  an item cannot do.

It creates and owns `identity_equipped_cosmetics`, selected with `database.type` in the settings
across SQLite, MySQL, PostgreSQL, MongoDB, and the central REST server.

```text
   bukkit (GUI, commands, listeners)
        │
        ▼
   MCIdentityCosmeticProvider  ──▶  SQLite | MySQL | PostgreSQL | MongoDB | central server
        │
        ▼
   identity_equipped_cosmetics
```

## Player scoping

Every row is keyed by the **player** UUID it belongs to.

## Integration boundary

```text
  MCIdentity ──(is this player loaded?)──▶ MCIdentityCosmetic
   identity, stats                          cosmetics, keyed by
                                            the player UUID
```

MCIdentity 9.0.0 is a **hard dependency**, verified at enable time. The only player data
this plugin reads from it is whether the player is loaded. It never reads or writes a
core table. MCIdentity also supplies the code its add-ons share: the database worker, the
central server client, and the connection retry.

[MCLibs](https://github.com/MCEngine/mclibs) is the other hard dependency. It supplies
the scheduler, the chat messages and the AI contract. Neither plugin is copied into the jar.

## Threading

`bukkit` targets the plain spigot-api and schedules through the MCLibs
`PlatformScheduler`, which works on SpigotMC, PaperMC and Folia. Database work runs on
the backend's own threads and hops back onto the thread that owns the player before
touching them.
