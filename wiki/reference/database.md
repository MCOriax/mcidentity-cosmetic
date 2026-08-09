# Data Storage

## Choosing a backend

Selected with `database.type` in `config.yml`:

- **SQLite** (default) — a zero-configuration local file; works out of the box.
- **MySQL** / MariaDB — for networks with an existing MySQL-compatible server.
- **PostgreSQL** — for networks that prefer PostgreSQL.
- **MongoDB** — document-oriented storage.
- **Central server** — the MCIdentity central REST server, sharing one
  authenticated API across a whole network.

See [`environment.md`](../environments/env.md) for the settings each one takes.

## Schema

Created automatically on first start, and re-run harmlessly on every start.

| Table | Contents |
|---|---|
| `identity_equipped_cosmetics` | The skin (Base64 head texture) and aura (system code) worn by an identity. |

Every row is keyed by an **identity** UUID. There is no player-keyed table in this
plugin, by design.

## What this plugin does not touch

It owns `identity_equipped_cosmetics` and nothing else. It never reads or writes `identity_keys`,
`identity_properties`, `identity_stats`, `identity_sessions`, or any other table
belonging to the core plugin — and never joins onto one. Storing the identity
UUID as an opaque key is what lets the two plugins upgrade independently.

Uninstalling this plugin means dropping only its own tables; core identity data
is untouched.

## Drivers

The SQLite and MySQL JDBC drivers ship with SpigotMC, PaperMC, and Folia. The
PostgreSQL driver and the MongoDB client are downloaded at runtime through the
`plugin.yml` `libraries` section rather than bundled, so no backend requires a
manual download and no driver is shaded into the jar.
