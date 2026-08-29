---
name: root-index
description: Router for the MCIdentityCosmetic repository — lists every local index, the shared router, and the declared overrides.
---

# Root Index

Every index this repository can reach. Read exactly one branch per task, plus
`memory-index.md`, which is read every session because continuity depends on it.

## Indexes

| Index | Scope | Load when |
|---|---|---|
| [`agents-index.md`](agents-index.md) | This repository's instruction set | You need a rule, skill, persona, or constraint specific to this repository. |
| `agents://index/root-index.md` | The shared instruction set | You need a branching, commit, pull request, planning, placement, versioning, or creator convention. |
| [`agent-wiki-index.md`](agent-wiki-index.md) | `.agents/wiki/` agent knowledge | You need orientation or an SOP written for agents. |
| [`project-wiki-index.md`](project-wiki-index.md) | `wiki/` human documentation | You need to read or write documentation a person will read. |
| [`memory-index.md`](memory-index.md) | `.agents/memory/` dynamic state | You need prior task state or must record progress. |
| [`logs-index.md`](logs-index.md) | `wiki/logs/` versioned change logs | You need release history or must record a change. |

## Shared Overrides

No overrides — this repository uses the shared set unchanged.

This file lists indexes only: never rules, never documentation, never a link to
leaf content. Adding, removing, or renaming any index updates this table in the
same commit; adding or dropping an override updates the override table in the
same commit.
