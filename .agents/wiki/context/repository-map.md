---
name: agent-wiki-context-repository-map
description: Orientation before touching this repository — module layout, entry points, build and test commands, generated paths, and the known gotchas.
---

# Repository Map

Read this before changing anything. It says where things are and what will bite
you; it does not restate the facts already written for humans in
[`../../../wiki/information/architecture.md`](../../../wiki/information/architecture.md)
— follow that link for the module and package narrative.

## What this repository is

The **MCIdentityCosmetic** plugin: a Gradle multi-project build that ships skins
and auras for MCIdentity identities across SpigotMC, PaperMC, and Folia from one
universal shaded jar. It is an add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, not a fork. It owns
the `identity_equipped_cosmetics` table and touches no other plugin's tables.

Group `io.github.mcoriax`, version `0.0.0`, Java toolchain **25**, Gradle wrapper
committed.

## Where the shared instruction set comes from

It is **not** in this repository. It is served over the `lxagents-agents-base`
MCP connector and addressed as `agents://{folder}/{file}.md`. Branching, commits,
pull requests, the task workflow, placement, versioning, and the creators all
live there. Never copy one of those files in — see
`agents://rules/duplicate-instruction-audit.md`.

`.claude/CLAUDE.md` exists because Claude Code reads `CLAUDE.md` and not
`AGENTS.md`. It is a single `@../AGENTS.md` import and carries no instruction
text of its own. Never paste `AGENTS.md` into it — a second copy overrides the
first by name and then goes stale, which is the failure the whole federation
exists to prevent.

## Module layout

Seven Gradle modules, declared in `settings.gradle`. Dependencies point downward
only; nothing below imports from something above it.

| Module | Java files | Holds | May import a platform type? |
|---|---|---|---|
| `api` | 9 | `CosmeticProvider`, `IdentitySource`, `IMCIdentityCosmeticDB`, and the `Cosmetics` / `ActiveIdentity` models | **No** — pure Java |
| `common` | 15 | `MCIdentityCosmeticManager`, the five backends under `db/` (with the shared `DatabaseExecutor` and `CosmeticSchema`), and the central-server client | **No** — pure Java |
| `bukkit` | 32 | Command dispatcher and one `CosmeticSubcommand` per subcommand, tab completer, GUI, listeners, permissions, `storage/CosmeticStorage` (backend creation and schema retry), `config/` (`AgentsSettings`, `DatabaseOptions`), the `Schedulers` registry, `MCIdentityProfessionSource` | Yes |
| `platforms:spigotmc` | 2 | `MCIdentityCosmeticPlugin` entry point | Yes |
| `platforms:papermc` | 2 | `MCIdentityCosmeticPlugin` entry point | Yes |
| `platforms:foliamc` | 3 | Entry point plus `FoliaPlatformScheduler` | Yes |
| `platforms:engine` | 3 | `MCIdentityCosmeticEnginePlugin` and `EngineSchedulers` — the universal jar that bundles the three above | Yes |

Package root is `io.github.mcoriax.mcidentitycosmetic` in every module.

Storage backends in `common/db/`: `SQLiteDB` (default), `MySQLDB`,
`PostgreSQLDB`, `MongoDB` — the SQL three over `AbstractSqlCosmeticDB` (MySQL and
PostgreSQL through `AbstractServerSqlCosmeticDB`), all four
on `DatabaseExecutor` (worker pool and failure semantics) and `CosmeticSchema`
(table, columns, shared DDL and upsert), plus `central/MCIdentityCosmeticCentralServer` for the REST backend. A
change to the storage contract lands in **every** backend in the same change.

## Commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile every module and run the full test suite |
| `./gradlew :common:test` | Data-layer tests only — the fastest useful loop |
| `./gradlew :platforms:engine:shadowJar` | Build the universal jar |
| `./gradlew publish` | Publish `api`, `common`, `bukkit` to GitHub Packages |

`publish` needs `GITHUB_ACTOR` and `GITHUB_TOKEN` in the environment. Only those
three modules publish; the platform jars are distributed as plugin artifacts.

Always use the committed wrapper. Never invoke a system-installed `gradle` — the
toolchain and the configuration cache are pinned through it.

## Entry points

* Runtime: `platforms/engine/.../MCIdentityCosmeticEnginePlugin.java`, declared as
  `main` in `platforms/engine/src/main/resources/plugin.yml`.
* Per-platform: each `platforms/*/…/MCIdentityCosmeticPlugin.java`.
* Command surface: `/cosmetic`, wired in `bukkit/commands/` — `MCIdentityCosmeticCommand`
  checks each `CosmeticSubcommand`'s node and dispatches (the handlers extend
  `PlayerSubcommand`); help and tab completion read
  the same list. Permission
  nodes under `mcoriax.mcidentity.cosmetic.*` declared in each `plugin.yml`.

## Leave these alone

* `build/`, `**/build/`, `out/`, `.gradle/` — all generated, all git-ignored.
* Every `plugin.yml` uses `${name}` and `${version}` tokens filled at build time.
  Do not hardcode a value into one.
* `gradle/wrapper/gradle-wrapper.jar` is committed on purpose.

## Gotchas

* **`plugin.yml` in the shaded jar.** All four modules ship one. `platforms/engine`
  filters every copy except its own so the universal jar carries a single
  authoritative descriptor. Adding a bundled dependency that ships a `plugin.yml`
  will silently reintroduce the collision.
* **Explicit shadowJar ordering.** `platforms:engine` declares `dependsOn` on each
  platform's `shadowJar` for both `compileJava` and its own `shadowJar`, because
  the three platform modules write their shadow jar to the thin jar's path.
  Gradle's task heuristics do not infer this — do not remove those lines.
* **Published artifact ids are qualified.** `artifactId` is
  `${rootProject.name}-${project.name}`, so `api` publishes as
  `mcidentity-cosmetic-api`. Without the prefix every plugin in the group would
  collide on a bare `io.github.mcoriax:api`.
* **MCIdentity is a hard dependency**, 4.2.0 or newer — the first release that exports
  the scheduler types this add-on shares. The plugin does not degrade to running without it.
* **Folia threading.** Never touch a `Player`, an `Inventory`, or the world from a
  database callback without going through `Schedulers` / `PlatformScheduler`.
  Review any such change against
  [`../sop/folia-compatibility-check.md`](../sop/folia-compatibility-check.md).
* **No CI workflows exist.** `.github/workflows/` is absent, so the gates in
  `.agents/workflows/ci-pipeline.md` are conventions a contributor runs locally,
  not something a forge enforces today.

## Tests

JUnit, one suite per module, run by `./gradlew build`. `common` carries the
`SQLiteCosmeticRoundTripTest`; each platform module carries a
`MCIdentityCosmeticPluginStructureTest` that asserts its descriptor and entry
point line up. Human-facing instructions are in
[`../../../wiki/guides/testing.md`](../../../wiki/guides/testing.md).
