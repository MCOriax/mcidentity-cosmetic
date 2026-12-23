# Testing

## Running the suite

```bash
./gradlew test
```

Or a single module:

```bash
./gradlew :common:test
```

The full build, including the shaded universal jar, runs with:

```bash
./gradlew build
```

## What is tested where

| Module | Coverage |
|---|---|
| `api` | The cosmetic model: blank values count as absent, and a long skin is kept whole. |
| `common` | The backend factory, the SQLite backend against a real database file, and the central server client against a stub server. A saved skin never clears the aura, the other way round, and a stopping server keeps queued saves. |
| `bukkit` | Logic that does not need a live server, with Bukkit types mocked: the service, each `/cosmetic` subcommand, the permission nodes, the storage start-up with its connection retry, the plugin descriptor, and the refusal of an old MCIdentity. |
| `tools` | The AI tool against a fake port. |

MySQL, PostgreSQL and MongoDB have no automated test: they need a server.

## Why no server is booted

The decision logic and the persistence layer are pure Java, so they can be
exercised directly. Tests that need Bukkit value types mock them rather than
starting a server.

## What a change must add

* A storage change needs a test that fails without it. Check the backends without a
  test by hand.
* A new column needs three tests: the round trip, the absent-value fallback, and
  a malformed value.
