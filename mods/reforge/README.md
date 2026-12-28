# Nadilion Reforge

Smelt a nearly broken iron chestplate for four ingots or cut worn leather
boots into two pieces of leather. You get half the original material cost,
rounded down, even when the item has just one use left.

## Recovering materials

Smelt gear in a furnace or blast furnace. Damage and enchantments don’t
change how much you get back. You lose the item and all its upgrades and
enchantments.

| Equipment | Material returned |
| --- | ---: |
| Sword, axe, pickaxe, hoe, shears | 1 |
| Helmet, boots | 2 |
| Leggings | 3 |
| Chestplate | 4 |
| Horse or nautilus armor | 3 |

Copper, iron and gold gear give you ingots. Diamond gear gives you diamonds,
and chainmail gives you iron nuggets. The amount for animal armor comes
from the seven pieces of leather needed to craft leather horse armor.

**Netherite equipment cannot be recycled.**

If an item costs only one unit of material, half rounds down to zero.
Reforge adds no recipe for those items. Existing nugget recipes for shovels,
spears and knives still work.

Empty buckets and spyglasses return one ingot. Clocks and both types of
compass return two.

## Cut leather with a knife

Use a tagged knife from a mod such as **Farmer’s Delight**. In either crafting
grid, combine the knife with a piece of leather armor, leather horse armor or
a saddle. Armor returns the amounts above in leather. Saddles return one
leather. The knife stays in the grid unchanged.

The `ndln_reforge:knives` item tag includes `c:tools/knife`, `c:tools/knives`,
`c:knives` and `farmersdelight:tools/knives` when present. Data packs can
add more knives to the tag.

## Optional integrations

- **Farmer’s Delight** supplies six tagged knives. Skillets return two iron ingots.
- **BetterEnd** supports thallasium and terminite gear, aeternium swords,
  and iron, gold and diamond hammers. Crystalite and aeternium
  armor return the metal of their terminite base. Forged tools use the cost
  of their parts, so one-ingot heads yield no new recipe.
- **BetterNether** supports cincinnasite gear and shears, diamond-upgraded
  cincinnasite tools and weapons, and nether ruby and flaming ruby gear.
  Upgrades return the original cincinnasite or ruby.

## Installation

**Minecraft Java Edition 26.3 · Fabric Loader 0.19.5+ · Fabric API for Minecraft 26.3 · Java 25+**

Place Nadilion Reforge and [NadilionLib](https://github.com/WardenDrew/nadilion-minecraft-mods/tree/main/mods/lib#readme)
1.0.1 or newer in your `mods` folder. For multiplayer, install both on the
server and each client. [Mod Menu](https://modrinth.com/mod/modmenu) is optional
on the client.
