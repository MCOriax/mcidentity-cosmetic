# Developer API

Other plugins can compile against the published `mcidentity-cosmetic-api` and
`mcidentity-cosmetic-common` modules.

## Coordinates

Published to the GitHub Maven registry under the `io.github.mcoriax` group:

| Artifact | Contents |
|---|---|
| `mcidentity-cosmetic-api` | Pure Java contracts: the cosmetic model and the persistence interface. |
| `mcidentity-cosmetic-common` | The provider facade and the storage backends. |
| `mcidentity-cosmetic-bukkit` | The Bukkit layer: GUI, listeners, and commands. |

Declare them `compileOnly` and add `MCIdentityCosmetic` to your `plugin.yml` `depend` or
`softdepend` list; the server provides the classes at runtime.

```groovy
// build.gradle
dependencies {
    // MCIdentityCosmetic — provided by the server at runtime, so compileOnly only.
    compileOnly 'io.github.mcoriax:mcidentity-cosmetic-api:0.0.0'
    compileOnly 'io.github.mcoriax:mcidentity-cosmetic-common:0.0.0'
    compileOnly 'io.github.mcoriax:mcidentity-cosmetic-bukkit:0.0.0'
}
```

> **Changed:** these artifactIds used to be the bare module names `api`,
> `common`, and `bukkit`. Every plugin in the `io.github.mcoriax` group published
> under those same coordinates, so nothing could depend on the core plugin and an
> add-on at once. The artifactId now matches the jar file name — for example
> `mcidentity-cosmetic-api-0.0.0.jar` resolves as
> `io.github.mcoriax:mcidentity-cosmetic-api`.

## Design guarantees

* **Pure Java boundary.** Nothing in `api` imports a Bukkit or Folia type.
* **Identity-keyed.** Every method takes an **identity** UUID, never a player
  UUID. The signature is where that distinction is enforced.
* **Async by default.** Anything touching storage returns a `CompletableFuture`.
  Never block on one from a game thread.
* **Optional over null.** Absent data is `Optional.empty()` or an empty map.

## What the API does not offer

* No player-keyed lookup. Resolve the player's active identity through
  MCIdentity first, then ask this plugin about that identity.
* No access to the core plugin's tables.
