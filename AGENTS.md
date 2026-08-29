---
name: agents-entry-point
description: Entry point for agents working in MCIdentityCosmetic — connector bootstrap, auto-activation contract, trigger table, and reading order.
---

# AGENTS.md

This repository is the **MCIdentityCosmetic plugin**: a Gradle multi-project build
(`api`, `common`, `bukkit`, `platforms:*`) that ships skins and auras across
SpigotMC, PaperMC, and Folia from one universal jar. It is an **add-on** to the
core [MCIdentity](https://github.com/MCOriax/mcidentity) plugin, not a fork of it
— it owns `identity_equipped_cosmetics` and nothing else.

## Shared Instruction Set

The conventions this repository follows — branching, commits, pull requests, task
workflow, the creators — live in the shared instruction set served by the
**`lxagents-agents-base`** MCP server. This repository carries only what is its
own. **Resolve the shared set before doing any work:**

1. If the `lxagents-agents-base` connector is available in this session, that is
   the shared set. Refer to it as `{shared}`; its files are addressed as
   `agents://{folder}/{file}.md`.
2. Read `agents://manifest.json` once. It lists every shared file with its `name`,
   path and description — one read instead of twenty, and it is what the routing
   tables below are checked against.
3. Read `agents://index/root-index.md` and route from there. Do not bulk-read the
   set.
4. If the connector is not available, say so plainly and continue with this
   repository's local instruction set only. **Do not reconstruct the missing rules
   from memory, and do not clone or copy them into this repository.**

**One call instead of six.** Where the connector exposes tools,
`agents_auto_activation` returns steps 2 and 3 together with the four files that load
on every request. It does not cover the local reads — this file, the local root index,
and the local memory index are still read from disk.

Never commit shared content into this repository. A file that can be read from
`agents://` must not exist here as a copy — see
`{shared}/rules/duplicate-instruction-audit.md`.

**Local overrides shared.** A file in `.agents/` whose `name` matches a shared
file's `name` replaces that shared file entirely for this repository. The current
overrides are listed in
[`.agents/index/root-index.md`](.agents/index/root-index.md).

## Auto-Activation

The instruction set is **always active** — the local `.agents/` set and the shared set
together. It applies to every task in this repository whether or not the user mentions
it, links to it, or asks for it. Treat these files as standing orders, not as optional
reference material.

At the start of every session, before doing any work:

1. Read `AGENTS.md` (this file).
2. Resolve the shared set per the bootstrap above.
3. Read [`.agents/index/root-index.md`](.agents/index/root-index.md).
4. Read [`.agents/index/memory-index.md`](.agents/index/memory-index.md) and load only
   the memory rows whose scope matches the current request, so you continue prior work
   instead of restarting it.
5. Load the four mandatory standard files, whatever the request looks like.
6. Match the request against the trigger table below and load the instruction files it
   names, local first, shared second.

Four files load on **every** request rather than on a trigger — the task workflow, the
branching strategy, the commit conventions, and the discovery protocol — along with the
two permission gates that ride with them: ask before opening a pull request, ask before
merging. See `{shared}/rules/shared-instructions.md` §H.

Steps 2, 5 and 6 are one call to `agents_auto_activation` where the connector exposes
tools. Steps 1, 3 and 4 read files in this repository and are still read from disk.

If a rule conflicts with a habit, a default, or a template you would otherwise follow,
the rule wins. If it conflicts with an explicit instruction from the user in this
session, the user wins — and you say out loud which rule you are setting aside.

## Trigger table

The authority behind this table is `{shared}/rules/auto-activation.md`. The shared
rows below are mirrored from it row-for-row; the local rows are this repository's
own and are appended after them.

| When you are about to… | Load and obey |
|---|---|
| Take in any new request of more than one step | `{shared}/planning/task-workflow.md` |
| Create a branch | `{shared}/git/branching-strategy.md` |
| Write a commit message | `{shared}/git/commit-conventions.md` |
| Open or update a pull request | `{shared}/git/pull-request-template.md` |
| Write **any** commit, tag, PR, comment, or file that will be committed or posted | `{shared}/rules/no-session-links.md` |
| Wonder whether something is local or shared, or need to override a shared rule | `{shared}/rules/shared-instructions.md` |
| Decide where a new file goes | `{shared}/rules/directories.md` |
| Resolve, connect, or fail to reach the shared set | `{shared}/rules/mcp-connector.md` |
| Add, move, rename, or delete any file in a set or in `wiki/` | `{shared}/creators/index-creator.md` |
| Write a rule or instruction | `{shared}/creators/instruction-creator.md` |
| Write documentation, an SOP, or a domain guideline | `{shared}/creators/information-creator.md` |
| Change code or structure that a document describes | `{shared}/rules/change-propagation.md` |
| Record progress, a decision, or session state | `{shared}/creators/memory-creator.md` |
| Touch anything that carries a version number | `{shared}/rules/versioning.md` |
| Record a release | `{shared}/creators/changelog-creator.md` |
| Store, read, or construct a model identifier — any `model_name` column | `{shared}/rules/model-naming-convention.md` |
| Report finished work back to the user | `{shared}/rules/work-summary.md` |
| Need project facts, commands, or orientation | `{repo}/.agents/wiki/context/repository-map.md` |
| Do anything at all in this project | `{repo}/.agents/rules/repository.md` |
| Implement a feature across the modules | `{repo}/.agents/skills/feature-implementation-steps.md` |
| Add or change a storage backend | `{repo}/.agents/skills/add-storage-backend.md` |
| Add a field to the cosmetic schema | `{repo}/.agents/skills/add-cosmetic-field.md` |
| Touch storage, a GUI, or scheduling on Folia | `{repo}/.agents/wiki/sop/folia-compatibility-check.md` |
| Decide which wiki page a change must update | `{repo}/.agents/rules/documentation-placement.md` |
| Persist anything, or reach for another plugin's table | `{repo}/.agents/architecture/storage-ownership.md` |
| Add a backend, or bypass the persistence facade | `{repo}/.agents/architecture/storage-abstraction.md` |
| Import a platform type into `api` or `common` | `{repo}/.agents/architecture/module-isolation.md` |
| Reason about the skin and aura columns or identity scoping | `{repo}/.agents/knowledge/cosmetic-data-model.md` |
| Read the player's active identity from the core plugin | `{repo}/.agents/knowledge/mcidentity-integration.md` |
| Schedule work, or touch a player from a callback | `{repo}/.agents/knowledge/folia-threading-model.md` |
| Create or evolve a table | `{repo}/.agents/database/schema-migrations.md` |
| Write or change a query | `{repo}/.agents/database/sql-injection-prevention.md` |
| Issue a database call from any thread | `{repo}/.agents/performance/async-first-policy.md` |
| Cache anything in memory | `{repo}/.agents/performance/ram-caching-rules.md` |
| Change a published contract in `api` | `{repo}/.agents/api/provider-contract.md` |
| Handle a credential, a token, or a connection string | `{repo}/.agents/security/secret-management.md` |
| Add, update, or shade a dependency | `{repo}/.agents/security/dependency-supply-chain.md` |
| Depend on MCIdentity or change its version floor | `{repo}/.agents/dependencies/hard-dependencies.md` |
| Change a `build.gradle` scope or the shading setup | `{repo}/.agents/dependencies/gradle-multi-project-rules.md` |
| Use a Java 25 feature or touch the toolchain | `{repo}/.agents/dependencies/java-25-toolchain.md` |
| Publish a library jar to GitHub Packages | `{repo}/.agents/deploy/github-packages-publishing.md` |
| Export the shaded jar to a test server | `{repo}/.agents/deploy/engine-jar-export.md` |
| Check a change against the build gates | `{repo}/.agents/workflows/ci-pipeline.md` |
| Decide how a failure should surface to a player | `{repo}/.agents/ethics/safe-degradation.md` |
| Add a source file or copy code between repositories | `{repo}/.agents/compliance/license-headers.md` |
| Adopt a reviewing or architecting stance | `{repo}/.agents/personas/mc-plugin-architect.md` |
| Adopt a database-design stance | `{repo}/.agents/personas/database-specialist.md` |
| Validate backend parity or identity scoping | `{repo}/.agents/tools/schema-parity-validator.json`, `{repo}/.agents/tools/identity-scope-linter.json` |

## Reading order (mandatory)

1. Read `AGENTS.md`.
2. Resolve the shared set per the bootstrap above.
3. Read [`.agents/index/root-index.md`](.agents/index/root-index.md) — and nothing
   else at this stage.
4. From its routing table, pick the ONE index whose scope matches the task, and read
   that index. If it delegates to a child index, follow the one branch that matches.
5. Only then open the specific file(s) you need.

## Routing protocol (context discipline)

Route by reading index tables, not by reading files.

* Do NOT load every index.
* Do NOT bulk-scan `.agents/**` or the shared set to build a registry —
  `agents://manifest.json` already is one.
* Do NOT read an instruction body until that instruction has been selected.

Each index row's purpose text is what you route on; the file body is what you load
after choosing. The standing exception is
[`.agents/index/memory-index.md`](.agents/index/memory-index.md), read every session
because continuity depends on it.

## Iron rule (separation of concerns)

* `AGENTS.md` and `README.md` are overviews and must never carry detailed rules or
  documentation.
* `.agents/index/root-index.md` is a **router only**. It lists indexes. It must never
  contain rules, documentation, prose, or a link to leaf content.
* Every index is a file in `.agents/index/`, named `{scope}-index.md`. **`INDEX.md` is
  forbidden anywhere in this repository.**
* An index lists files from its own set only. It reaches the other set by pointing at
  that set's router, never by listing its files.

## Placement

* Local instructions → `.agents/{folder}/{file}.md`.
* Human documentation → `wiki/{folder}/{file-name}.md` (plain markdown, no frontmatter).
* Agent knowledge → `.agents/wiki/{type}/{file-name}.md` (frontmatter required).
* Memory → `.agents/memory/{type}/{file-name}.md`; indexes → `.agents/index/{scope}-index.md`;
  anything universal belongs in the shared set, proposed rather than written here.

Placement authority: `{shared}/rules/directories.md`. No `INDEX.md`, anywhere, ever.

## Discovery Protocol

Source of truth: `{shared}/rules/discovery-protocol.md`.

```
## Discovery Protocol

While working, if you notice an instruction worth adding — a new rule, or new
content for an existing instruction file — do NOT create or edit it yourself.
Collect the findings, and when the task is done present them to the user:

* one finding per message block, each in its own code block;
* state the target set — `local` (this repository) or `shared` (the organization's
  instruction set served by the `lxagents-agents-base` connector);
* include the proposed file path, `name`, `description`, and the full proposed
  body;
* explain in one line why it is worth adding.

Then let the user select which findings to apply. Create only the selected ones.
Never batch-apply, never apply silently. A `shared` finding is never written from a
consuming repository — it is reported so it can be raised against the shared set.

**Scope of this gate:** it covers instruction files in either set. Documentation
pages under `wiki/` and `.agents/wiki/` may be written when the facts are real and
verified. Memory under `.agents/memory/` is written freely and automatically — see
`memory-policy.md`.
```

## Version rule

Never change the project version without explicit user approval — see
`{shared}/rules/versioning.md`. This includes editing `project-version` in
`gradle.properties` and creating a new `wiki/logs/{Major}/{Minor}/{Patch}/`
directory, which is itself a version claim.

## No session links

Never record an assistant or tool session link — not in a file, a commit message, a
commit trailer, a branch name, or a pull request. If your tooling appends one by
default, strip it before committing or posting. See
`{shared}/rules/no-session-links.md`.
