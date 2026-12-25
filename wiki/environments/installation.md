# Installation

## Server requirements

* **Java 25** or newer.
* A **SpigotMC**, **PaperMC**, or **Folia** server on the `26.3` or `26.4` API line.
* **MCLibs 0.7.0 or newer**, a hard dependency.
* **MCIdentity 7.0.0 or newer**, a hard dependency. On an older one this plugin logs an
  error and disables itself.
* **MCAgents 7.0.0 or newer**, only for the AI tool.

No external database is required by default — SQLite works out of the box.

## Installing

1. Place `MCIdentityCosmetic-<version>.jar` into the server's `plugins/` folder,
   alongside MCLibs and MCIdentity.
2. Restart the server. The plugin writes `plugins/MCIdentityCosmetic/config.yml` and
   uses a SQLite file.
3. To use another storage, set `database.type` in that file and restart.

The same universal jar runs on all three platforms; the server type is detected
at enable time.

## What happens if a dependency is missing

The server refuses to load the plugin and names the missing one.

## Building from source

```bash
./gradlew build
```

The Gradle toolchain downloads its own JDK 25, so no local Java 25 install is
needed. The universal jar is produced by the `bukkit` module in
`build/libs/`.

The build compiles against the published MCLibs and MCIdentity libraries from GitHub
Packages, which needs `GITHUB_ACTOR` and `GITHUB_TOKEN` in the environment (a token
with `read:packages`). Offline, run `./gradlew publishToMavenLocal` in the
MCLibs and MCIdentity checkouts first and add `mavenLocal()` through a Gradle init script.
