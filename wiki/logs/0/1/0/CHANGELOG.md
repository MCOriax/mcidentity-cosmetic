# Changelog — 0.1.0

**Released:** 2026-10-25

The first release of the add-on: skins and auras equipped per MCIdentity
identity, stored in its own `identity_equipped_cosmetics` table across five
backends, built against Minecraft 26.3, published only when a `release/{version}`
pull request merges, and exposed to MCAgents as a read-only AI tool.

## Added

- The cosmetic system, moved into this plugin: the `Cosmetics` model, the
  `ActiveIdentity` pair, and the `IdentitySource` and `CosmeticProvider`
  contracts in `api`, with the `IMCIdentityCosmeticDB` persistence contract.
- Persistence for `identity_equipped_cosmetics` across SQLite, MySQL,
  PostgreSQL, MongoDB and the central REST server, keyed by identity UUID with
  no foreign key onto a core table. The skin and the aura are written as
  separate single-field updates, so changing one never clears the other.
- The cosmetic menu (`OpenCosmeticGui`, `CosmeticGuiListener`), the
  `MCIdentityCosmeticCommand`, and the cancellable `MCIdentityCosmeticSetEvent`.
  The wearer is resolved through `MCIdentityBridge`, which fails closed to
  showing nothing.
- A permission node per command under `mcoriax.mcidentity`, held as constants
  in `bukkit/permission/Permissions.java`, with `.admin` and `.*` parents, and
  `MCIdentityCosmeticTabCompleter`, which only offers subcommands the player is
  allowed to run.
- `.github/workflows/publish.yml` and `release.yml`, thin callers of the shared
  `MCEngine/actions` workflows. Release attaches
  `MCIdentityCosmetic-{version}.jar` from `platforms/engine`.
- The pure Java `tools` module (`mcidentity-cosmetic-tools`) with one read-only
  MCAgents tool, `get_my_cosmetics`, registered through
  `bukkit/bridge/mcagents/MCAgentsToolRegistrar.java` and bound by reflection.
  Every `plugin.yml` soft-depends on `MCAgents`. Documented in
  `wiki/reference/ai-tools.md`.
- `.agents/memory/decisions/shared-scheduler.md`, recording why the add-on
  shares the core's scheduler types but keeps its own `Schedulers` registry.

## Changed

- Publish now runs only after a `release/{version}` pull request merges into
  `master`, instead of on every push; `workflow_dispatch` on `master` stays as a
  retry. Release follows Publish runs on `release/**` and `master`. Nothing to
  do for a reader beyond cutting releases from a `release/{version}` branch.
- The platform modules compile against the Minecraft 26.3 server APIs (spigot
  `26.3-R0.1-SNAPSHOT`, paper `26.3.build`, folia `26.3.build.5-alpha`);
  `org.jetbrains:annotations` is declared `compileOnly` in `bukkit`.
- The add-on compiles against the core's `mcidentity-bukkit` module and uses
  its shared `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler`;
  the minimum supported MCIdentity version is 4.2.0.
- The central server backend reuses the core plugin's `CentralHttpClient`
  instead of its own HTTP code.
- Published artifact ids are qualified with the plugin name —
  `io.github.mcoriax:mcidentity-cosmetic-{api,common,bukkit}` — so they no
  longer collide with the core and the sibling add-ons.
  `wiki/reference/api.md` shows the full dependency coordinates.
- Third-party dependencies moved to their current releases: Paper API, Gson
  2.14.0, PostgreSQL driver 42.7.13, MongoDB sync driver 5.9.1, SQLite JDBC
  3.53.2.1.

## Removed

- The add-on's own copies of `PlatformScheduler`, `PlatformTask` and
  `BukkitPlatformScheduler`, replaced by the core's shared types.

## Fixed

- The Release caller grants `packages: read` and the shared workflows pass the
  package token to every Gradle step (MCEngine/actions#2), so a Release run no
  longer fails to start.
