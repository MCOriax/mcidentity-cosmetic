# Data Storage

## Choosing a backend

Selected with `database.type` in the settings:

- **SQLite** (default) — a zero-configuration local file; works out of the box.
- **MySQL** / MariaDB — for networks with an existing MySQL-compatible server.
- **PostgreSQL** — for networks that prefer PostgreSQL.
- **MongoDB** — document-oriented storage.
- **Central server** — the MCIdentity central REST server, sharing one
  authenticated API across a whole network.

See [Environment & Configuration](../environments/env.md) for the settings each one takes.

## Schema

Created automatically on first start, and re-run harmlessly on every start.

| Table | Contents |
|---|---|
| `identity_equipped_cosmetics` | The skin (Base64 head texture) and aura (system code) worn by a player, keyed by `player_uuid`. |

Every row is keyed by the **player** UUID. Since MCIdentity 5.0.0 a player has one
character, so their cosmetics follow them whichever profession they wear.

## What this plugin does not touch

It owns `identity_equipped_cosmetics` and nothing else. It never reads or writes `player_stats`,
`player_professions`, `player_profession_progress`, or any other table
belonging to the core plugin — and never joins onto one. Storing the player
UUID as an opaque key is what lets the two plugins upgrade independently.

Uninstalling this plugin means dropping only its own tables; core player data
is untouched.

## Saving and stopping

Saves run in the background. When the server stops, the plugin waits for the saves
still queued: up to ten seconds for a database, and the request timeout plus five
seconds for the central server.

A save that fails is logged in the console, and the player is told that it was not saved.
A player makes one change at a time: a second one waits until the first is stored.

## Drivers

The SQLite and MySQL JDBC drivers ship with SpigotMC, PaperMC, and Folia. The
PostgreSQL driver and the MongoDB client come with MCLibs: the server downloads
them on the first start. No backend requires a manual download, and no driver is
shaded into the jar.
