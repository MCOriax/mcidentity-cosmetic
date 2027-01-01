---
name: Secret Management
description: Where MCIdentityCosmetic's database credentials, central server token and build credentials come from, and how they must never leak.
tags:
  - agents/domain
  - area/security
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - bukkit/
  - gradle.properties
updated: 2026-12-26
---

# Secret Management

* Database credentials and the `central_server.token` live in the settings of MCLibs and are read at
  enable time. Never hardcode them and never commit a filled-in config.
* `central_server.token` should hold an issued key (`mcc_...`), one per game server. MCLibs
  signs the requests with it and does not send it. The master key also works.
* Never log a connection string, a password or a bearer token, not even inside a logged
  exception message.
* Build and publish credentials are `GITHUB_ACTOR` and `GITHUB_TOKEN`, read from the
  environment ([[gradle-multi-project-rules]]).
* Environment variables are documented with placeholder values on the page named in
  [[documentation-placement]].
