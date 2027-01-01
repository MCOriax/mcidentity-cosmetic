---
name: Cosmetics Need No Profession
description: Only a loaded MCIdentity player gates cosmetics; MCIdentityProfessions is not a dependency.
tags:
  - agents/decision
status: accepted
date: 2027-01-01
---

# Cosmetics Need No Profession

## Context

MCIdentity 9.0.0 holds only the identity system. Professions are in MCIdentityProfessions, which a server may not run. The worn-profession gate only meant "online and loaded".

## Decision

Gate reads and saves on `MCIdentityProvider#getSession`. Do not depend on MCIdentityProfessions.

## Consequences

- Cosmetics work on a server without professions.
- The minimum core is 9.0.0.
