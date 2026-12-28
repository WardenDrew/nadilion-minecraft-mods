# Nadilion Soulballs

Bring an animal home without a long trip on a lead. Throw a Soulball to
capture a mob, then release it somewhere else or use it to change a monster
spawner.

## Craft a Soulball

1. **Cold Soulball Core.** Put soul sand in the center, lapis lazuli above
   and below it, and gold nuggets in the six remaining slots.
2. **Fused Soulball Core.** Smelt the cold core in a furnace or blast furnace.
3. **Soulball.** Put the fused core in the center with redstone dust to its
   left and right. Fill the top and bottom rows with iron nuggets.

## Catch a mob

Throw an empty ball directly at a mob. The ball pulls the mob closer and
tries to capture it. The throw deals no damage, but a mob that escapes may fight back
or flee. Soulballs pass through players.

Injured mobs are easier to catch. **Misses and failed attempts cost a ball.**

| Target | At full health | At 10% health or less |
| --- | ---: | ---: |
| Most eligible mobs | 10% | 100% |
| Easy captures, including farm animals, horses and most fish | 50% | 100% |

The Ender Dragon, Wither and Warden cannot be captured. With **Naturalist**
installed, animals such as deer, ducks and capybaras count as easy captures.

## Use a filled Soulball

Pick up the ball that drops after a successful catch. Each filled ball holds
one mob and takes up one inventory slot.

- **Release the mob.** Throw the ball at a block. The mob returns at full health
  and forgets its previous target. Hostile mobs can attack again.
- **Change a spawner.** Right-click a monster spawner with the ball to set
  its mob type. This works even without Nadilion Spawners.

Both actions consume the ball. Filled Soulballs keep their captured mobs when
you upgrade.

## Customizing capture rules

Data packs can add entity types to `ndln_soulballs:soulball_blacklist` to
prevent captures or to `ndln_soulballs:soulball_easy_capture` to improve the odds.

## Installation

**Minecraft Java Edition 26.3 · Fabric Loader 0.19.5+ · Fabric API for Minecraft 26.3 · Java 25+**

Place Nadilion Soulballs and [NadilionLib](https://github.com/WardenDrew/nadilion-minecraft-mods/tree/main/mods/lib#readme)
1.0.1 or newer in your `mods` folder. For multiplayer, install both on the
server and each client. [Mod Menu](https://modrinth.com/mod/modmenu) is optional
on the client.
