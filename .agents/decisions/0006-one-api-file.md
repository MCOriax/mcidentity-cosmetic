---
name: One API File
description: MCIdentityCosmeticProvider is the whole API, replaces the CosmeticProvider interface, and is registered with Bukkit's services manager.
tags:
  - agents/decision
related:
  - "[[provider-contract]]"
date: 2026-12-24
status: accepted
updated: 2026-12-24
---

# One API File

## Context

The same three functions were declared in `CosmeticProvider`, repeated by a provider class
with a static `instance`. MCIdentity 7.0.0 also dropped its static lookups.

## Decision

`common/.../MCIdentityCosmeticProvider` is the only declaration of the API. It only guards
and delegates, and is registered with Bukkit's services manager. `CosmeticProvider` and the
static `instance` are removed; `IMCIdentityCosmeticDB` declares the storage operations.
MCIdentity 7.0.0 is required.

## Consequences

* Breaks plugins that used `CosmeticProvider` or `instance`: a minor version below 1.0.0.
* A new API function is added only in the provider; logic goes in another class.
* The server refuses to run this plugin on MCIdentity older than 7.0.0.
