---
name: mcidentitycosmetic-draw-aura
description: Lets another plugin draw the aura a player wears in MCIdentityCosmetic, which stores only the aura code. Use it when players should see an effect for their aura.
metadata:
  tags: agents/skill plugin/mcidentitycosmetic
  updated: "2026-12-24"
---

# Draw the Aura of a Player

MCIdentityCosmetic stores an aura code and draws nothing. Your plugin decides what each code looks like.

## When to Use

- You want particles or another effect around players who wear an aura.

There is no aura registry. You match the stored text yourself. Unknown codes should draw nothing.

## Prerequisites

- Java 25, and a plugin for SpigotMC, PaperMC or Folia that already has the server API.
- The server runs MCIdentityCosmetic 0.8.0 with MCLibs and MCIdentity 7.0.0 or newer.
- `plugin.yml` of your plugin:

```yaml
depend: [MCLibs, MCIdentityCosmetic]
```

- `build.gradle` of your plugin. The environment variables `GITHUB_ACTOR` and `GITHUB_TOKEN` hold a
  GitHub account and a token that can read packages. The account needs access to the repositories.

```groovy
repositories {
    maven {
        url = 'https://maven.pkg.github.com/MCOriax/mcidentity-cosmetic'
        credentials {
            username = System.getenv('GITHUB_ACTOR')
            password = System.getenv('GITHUB_TOKEN')
        }
    }
    maven {
        url = 'https://maven.pkg.github.com/MCEngine/plugin-libs'
        credentials {
            username = System.getenv('GITHUB_ACTOR')
            password = System.getenv('GITHUB_TOKEN')
        }
    }
}

dependencies {
    compileOnly 'io.github.mcoriax:mcidentity-cosmetic-api:0.10.0'
    compileOnly 'io.github.mcoriax:mcidentity-cosmetic-common:0.10.0'
    compileOnly 'io.github.mcengine:plugin-libs-bukkit:0.5.0'
}
```

- Never shade these libraries into your jar. The server already runs them.

## Steps

1. Add the listener. It reads the aura when the player joins and then every 5 seconds. Reading again is needed,
   because a change made by another plugin through the API fires no event.

```java
package com.example.yourplugin;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcoriax.mcidentitycosmetic.common.MCIdentityCosmeticProvider;

import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Draws auras. Needs MCLibs and MCIdentityCosmetic in depend. */
public final class AuraPainter implements Listener {

    private static final long STEP_TICKS = 10L;
    private static final int READ_EVERY = 10; // 10 steps of 10 ticks is 5 seconds

    private final MCIdentityCosmeticProvider cosmetics =
            Bukkit.getServicesManager().load(MCIdentityCosmeticProvider.class);
    private final PlatformScheduler scheduler;
    private final Map<UUID, String> auras = new ConcurrentHashMap<>();

    public AuraPainter(Plugin plugin) {
        this.scheduler = PlatformSchedulers.create(plugin);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (cosmetics != null) {
            step(event.getPlayer(), 0);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        auras.remove(event.getPlayer().getUniqueId());
    }

    /** Runs on the player's thread and schedules itself again while the player stays. */
    private void step(Player player, int count) {
        if (!player.isOnline()) {
            return;
        }
        UUID uuid = player.getUniqueId();
        if (count % READ_EVERY == 0) {
            cosmetics.getCosmetics(uuid).thenAccept(worn -> scheduler.runForEntity(player, () -> {
                if (!player.isOnline()) {
                    return;
                }
                if (worn.hasAura()) {
                    auras.put(uuid, worn.aura());
                } else {
                    auras.remove(uuid);
                }
            }));
        }
        Particle particle = particle(auras.get(uuid));
        if (particle != null) {
            player.getWorld().spawnParticle(particle, player.getLocation().add(0, 1, 0), 5, 0.4, 0.6, 0.4, 0);
        }
        scheduler.runForEntityLater(player, () -> step(player, count + 1), STEP_TICKS);
    }

    /** Your codes. Change them to the codes your server uses. */
    private static Particle particle(String code) {
        if (code == null) {
            return null;
        }
        return switch (code) {
            case "ember" -> Particle.FLAME;
            case "heart" -> Particle.HEART;
            default -> null;
        };
    }
}
```

2. Register it in `onEnable`:

```java
getServer().getPluginManager().registerEvents(new AuraPainter(this), this);
```

3. Know what you get:

   - `CompletableFuture<Cosmetics> getCosmetics(UUID playerUuid)` on `MCIdentityCosmeticProvider`, loaded from
     Bukkit's services manager. It is `null` while MCIdentityCosmetic is disabled (`enable: false` is its default).
   - `Cosmetics(String skin, String aura)` with `hasAura()`. Nothing stored or failing storage gives no aura.
   - The future completes on a storage thread, so the example goes back through `runForEntity`.
   - The aura stays stored when the player wears no profession.
   - To react faster to `/cosmetic aura`, also listen to
     `io.github.mcoriax.mcidentitycosmetic.bukkit.event.MCIdentityCosmeticSetEvent` (artifact
     `io.github.mcoriax:mcidentity-cosmetic-bukkit:0.10.0`). Use `@EventHandler(priority = EventPriority.MONITOR,
     ignoreCancelled = true)`, check `getKind() == MCIdentityCosmeticSetEvent.Kind.AURA`, and take `getValue()`
     (`null` means cleared). It fires before the value is stored, so do not read storage in the handler.
     The `/cosmetic` command is the only thing that fires it.

## Verification

1. Run `/cosmetic aura ember` as an operator who wears a profession. Flames appear within 5 seconds.
2. Run `/cosmetic aura clear`. They stop within 5 seconds.
