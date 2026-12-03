---
name: Secret Management
description: Where MCIdentityCosmetic's database credentials, central server token and build credentials come from, and how they must never leak.
---

# Secret Management

* Database credentials and the `central_server.token` live in `config.yml` and are read at
  enable time. Never hardcode them and never commit a filled-in config.
* Never log a connection string, a password or a bearer token, not even inside a logged
  exception message.
* Build and publish credentials are `GITHUB_ACTOR` and `GITHUB_TOKEN`, read from the
  environment ([`../dependencies/gradle-multi-project-rules.md`](../dependencies/gradle-multi-project-rules.md)).
* Environment variables are documented with placeholder values on the page named in
  [`../rules/documentation-placement.md`](../rules/documentation-placement.md).
