# Developer API

Other plugins can compile against the published `mcidentity-cosmetic-api` and
`mcidentity-cosmetic-common` modules.

## Coordinates

Published to the GitHub Maven registry under the `io.github.mcoriax` group:

| Artifact | Contents |
|---|---|
| `mcidentity-cosmetic-api` | Pure Java contracts: `CosmeticProvider`, the `Cosmetics` record and the persistence interface. |
| `mcidentity-cosmetic-common` | The provider facade and the storage backends. |
| `mcidentity-cosmetic-bukkit` | The Bukkit layer: plugin class, `MCIdentityCosmeticSetEvent`, GUI, listeners and commands. |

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

## Reading and saving cosmetics

`MCIdentityCosmeticProvider.instance` is set once this plugin is enabled:

```java
MCIdentityCosmeticProvider.instance.getCosmetics(playerUuid)
        .thenAccept(cosmetics -> /* cosmetics.skin(), cosmetics.aura(), off the game thread */);
```

`saveSkin` and `saveAura` each change one field and leave the other as it is. They skip
the worn-profession check and `MCIdentityCosmeticSetEvent`, which only `/cosmetic` uses.

## Design guarantees

* **Pure Java boundary.** Nothing in `api` imports a Bukkit or Folia type.
* **Player-keyed.** Every method takes the player's own UUID; since MCIdentity
  5.0.0 a player has one character.
* **Async by default.** Anything touching storage returns a `CompletableFuture`.
  Never block on one from a game thread.
* **No null result.** A player with nothing saved gets `Cosmetics.NONE`.

## What the API does not offer

* No profession-keyed lookup: cosmetics do not change with the worn profession.
* No access to the core plugin's tables.
