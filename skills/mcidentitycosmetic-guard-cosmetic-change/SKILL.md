---
name: mcidentitycosmetic-guard-cosmetic-change
description: Lets another plugin react to or refuse a skin or aura change made with the cosmetic command of MCIdentityCosmetic, through MCIdentityCosmeticSetEvent. Use it when only some players may wear some values.
metadata:
  tags: agents/skill plugin/mcidentitycosmetic
  updated: "2026-12-24"
---

# Refuse a Cosmetic Change

MCIdentityCosmetic fires one cancellable event before a command changes a skin or aura.

## When to Use

- Your plugin limits which skin or aura a player may choose, or records the choices.

Not for drawing an aura, and not for changes made through the API, which fire no event.

## Prerequisites

- Java 25, and a plugin for SpigotMC, PaperMC or Folia that already has the server API.
- The server runs MCIdentityCosmetic 0.8.0 with MCLibs and MCIdentity 7.0.0 or newer.
- `plugin.yml` of your plugin:

```yaml
softdepend: [MCIdentityCosmetic]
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
}

dependencies {
    compileOnly 'io.github.mcoriax:mcidentity-cosmetic-api:0.14.0'
    compileOnly 'io.github.mcoriax:mcidentity-cosmetic-common:0.14.0'
    compileOnly 'io.github.mcoriax:mcidentity-cosmetic-bukkit:0.14.0'
}
```

- Never shade these libraries into your jar. The server already runs them.

## Steps

1. Add the listener:

```java
package com.example.yourplugin;

import io.github.mcoriax.mcidentitycosmetic.bukkit.event.MCIdentityCosmeticSetEvent;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/** Keeps the dragon aura for its owners. Registered only when MCIdentityCosmetic runs. */
public final class AuraGuard implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onSet(MCIdentityCosmeticSetEvent event) {
        if (event.getKind() == MCIdentityCosmeticSetEvent.Kind.AURA
                && "dragon".equals(event.getValue())
                && !event.getPlayer().hasPermission("yourplugin.aura.dragon")) {
            event.setCancelled(true);
        }
    }
}
```

2. Register it in `onEnable`, only when MCIdentityCosmetic runs:

```java
if (getServer().getPluginManager().isPluginEnabled("MCIdentityCosmetic")) {
    getServer().getPluginManager().registerEvents(new AuraGuard(), this);
}
```

3. Know the event:

   - `io.github.mcoriax.mcidentitycosmetic.bukkit.event.MCIdentityCosmeticSetEvent`, cancellable.
   - `Player getPlayer()`, `UUID getPlayerUuid()`.
   - `MCIdentityCosmeticSetEvent.Kind getKind()`: `SKIN` or `AURA`.
   - `String getValue()`: the new value, `null` when cleared. It is what the player typed.
   - Fired only by `/cosmetic skin` and `/cosmetic aura`, before the value is stored, on the thread of the command.
     Writes through `saveSkin` and `saveAura` fire nothing. A player who wears no profession fires nothing.
   - A cancelled change stores nothing, and the player is told it was refused.

## Without MCIdentityCosmetic

The listener is never registered and its class is never loaded.

## Verification

1. Without the permission, run `/cosmetic aura dragon`. It is refused.
2. Run `/cosmetic aura ember`. It is stored.
