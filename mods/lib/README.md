# NadilionLib

NadilionLib is the shared library for Nadilion mods. Install it once, whether
you play with a single mod like XP Storage or the whole collection.

## What does it do?

The library handles shared features such as inventory screens, item registration
and experience calculations. It also helps older HaskellFam worlds recognize
items and blocks that now belong to individual Nadilion mods.

**Installing the library alone adds no gameplay content.** Choose the gameplay
mods you want and leave the others out.

## Installation

**Minecraft Java Edition 26.3 · Fabric Loader 0.19.5+ · Fabric API 0.170.0+26.3 · Java 25+**

Put one copy of NadilionLib in your `mods` folder alongside your Nadilion mods.
For multiplayer, install the library on the server and each client.

If you use [Mod Menu](https://modrinth.com/mod/modmenu), enable the option to
show libraries to find NadilionLib in the list.

## Moving from HaskellFam

Back up the world before you open it. Remove the old HaskellFam JAR and install
NadilionLib **and every mod that provides content used by the save**. For
example, a world with XP Obelisks needs Nadilion XP Storage to load those blocks.

See the [upgrade guide](https://github.com/WardenDrew/mc-haskellfam-mod#upgrading-an-existing-world)
for the full checklist.
