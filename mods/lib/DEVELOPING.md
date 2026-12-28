# Developing with NadilionLib

NadilionLib is a standalone Fabric library under `com.nadilion.lib`. It
registers no gameplay content. Run `./build.sh` from the repository root to
build all mods. To deploy just the library, run `./deploy.sh`, press Space
to clear all selections, then select NadilionLib and press Enter.

## Use it from another mod

Add this dependency to your mod’s `build.gradle`.

```groovy
dependencies {
    implementation project(':lib')
}
```

Add `"ndln_lib": ">=${lib_version}"` to `depends` in your mod’s
`fabric.mod.json`. The root build reads the library version from
[mods.json](../../mods.json). In that file, add `"ndln_lib"` to your mod’s
`depends` array so deployment includes the library JAR.

## Helpers

- `mixin.BaseSpawnerAccessor` sets spawn potentials and the next spawn data.
  `mixin.ExperienceOrbAccessor` reads the number of merged orbs.
- `registry.ModRegistry` takes the owning mod's namespace and registers items,
  blocks, block items, block entities, menus, entity types, spawn eggs, sounds
  and creative tab entries. Call the helpers during mod initialization.
  Use `new ModRegistry(modId)` for new mods. Extracted mods use
  `ModRegistry.fromHaskellFam(modId)` to accept legacy IDs on load. Registry
  aliases point to the new entries, so saving writes each mod's own namespace.
- `inventory.InventoryBlockEntity` persists a fixed inventory with vanilla
  container serialization. `ContainerMenu` handles shift-click for container
  slots followed by the standard player inventory. Use `FilteredSlot` for
  placement rules and override `moveFromPlayer` for custom routing.
- `client.gui.ContainerScreens` registers container screens and
  `client.gui.ContainerPanel` draws backgrounds and slot borders.
  Reference these only from client code.
- `experience.Experience` converts XP points and levels, calculates a player's
  spendable points and prices level changes while preserving partial progress.
- `world.BlockScanner.forEach` visits matching blocks within a sphere. It
  searches only loaded chunks, skips empty sections and checks each section’s
  palette before scanning individual blocks.
- `compatibility.CompatPacks.register` enables a built-in resource pack when a
  specified companion mod is installed.

See [XP Storage](../xpstorage/src/main/java/com/nadilion/xpstorage) for examples of registration, inventory menus, screens and XP calculations.
