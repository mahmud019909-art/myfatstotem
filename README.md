# FX Fast Totem Equip

Client-side Fabric mod for **Minecraft Java 26.3**.

**SHIFT + RIGHT-CLICK** a Totem of Undying anywhere in your inventory (hotbar or main inventory,
in the survival inventory or any container screen that shows your inventory) and it is moved into
your offhand instantly.

- Offhand already occupied: nothing happens (the click is swallowed, so the totem is not moved
  anywhere else by vanilla shift-click either).
- Item on the cursor: the mod does not interfere.
- Armor slots, the offhand slot itself and non-inventory containers are ignored.
- The creative inventory tab screen uses its own slot wrappers and is not supported.
- Works on servers too: it sends the same offhand-swap action as pressing the swap-offhand key over a slot.

## Versions (from the official FabricMC `fabric-example-mod` branch `26.3`)

| Component   | Version         |
|-------------|-----------------|
| Minecraft   | 26.3            |
| Java        | 25              |
| Loom        | 1.19-SNAPSHOT (plugin id `net.fabricmc.fabric-loom`) |
| Loader      | 0.20.1          |
| Fabric API  | 0.167.0+26.3    |
| Gradle      | 9.8.2 (wrapper) |

26.3 is unobfuscated, so there is no mappings dependency; the code uses Mojang names.

## Build

Requires JDK 25 and network access to `maven.fabricmc.net`, Mojang's servers and `services.gradle.org`.

```
./gradlew build          # Windows: gradlew.bat build
```

The mod jar is `build/libs/FX-Fast-Totem-Equip-1.0.0.jar` (the `-sources` jar is not the mod).
Rename it to `FX-Fast-Totem-Equip-26.3.jar` if you want that exact file name.

## Install

Put the jar in `.minecraft/mods` together with Fabric API for 26.3 and Fabric Loader 0.20.1 or newer.

## Layout

- `src/client/java/dev/fx/fasttotemequip/client/FastTotemEquipClient.java` – the logic (Fabric screen mouse events)
- `src/client/java/dev/fx/fasttotemequip/client/mixin/AbstractContainerScreenAccessor.java` – hovered-slot accessor
- `src/client/resources/fxfasttotemequip.client.mixins.json`
- `src/main/resources/fabric.mod.json`
