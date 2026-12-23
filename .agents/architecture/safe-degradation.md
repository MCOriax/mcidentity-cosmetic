---
name: Safe Degradation
description: How MCIdentityCosmetic fails when storage or MCIdentity misbehaves, so players see nothing rather than an error or the wrong data.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[hard-dependencies]]"
  - "[[storage-abstraction]]"
source-paths:
  - common/
  - bukkit/
updated: 2026-12-22
---

# Safe Degradation

## Reads and writes fail soft

`common/db/DatabaseExecutor` owns these semantics for every backend:

* A failed read resolves to its fallback and logs. The player sees an empty GUI, not an
  error.
* A failed write logs and completes. It never throws into a listener.
* Never retry in a tight loop, and never block a region thread waiting.

## Schema setup fails loud

Schema initialization is the exception: a server with no table cannot store anything. Its
future fails, and `bukkit/storage/CosmeticStorage` has the core's
`StorageRetry` report and repeat it.

## Never show the wrong data

If the worn profession cannot be resolved, show nothing and save nothing. Never fall back
to another key. An empty GUI is correct; someone else's data is not.

## Startup

The server does not load this plugin without MCLibs or MCIdentity. An MCIdentity older than
the minimum version, an unknown `database.type` or a central server URL that is not http or
https disables it with one severe log message ([[hard-dependencies]]).
