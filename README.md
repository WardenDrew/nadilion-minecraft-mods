# Nadilion mods for Minecraft

[For players](#for-players) · [For developers](#for-developers) · [Household deployment](#household-deployment)

## For players

These mods run on **Minecraft Java Edition 26.3** with Fabric. Put
[Fabric API](https://modrinth.com/mod/fabric-api) for Minecraft 26.3,
NadilionLib and the Nadilion mods you want in your `mods` folder.
For multiplayer, install the same set on the server and each client.

Each player guide covers recipes, controls and compatibility.

| Player guide | What it does | Fabric ID |
| --- | --- | --- |
| [NadilionLib](mods/lib/README.md) | Shared library for Nadilion mods. | `ndln_lib` |
| [Nadilion Reforge](mods/reforge/README.md) | Recover metal, diamonds and leather from worn gear. | `ndln_reforge` |
| [Nadilion Casual Mode](mods/casualmode/README.md) | Fish faster and get more drops from ores and mobs. | `ndln_casualmode` |
| [Nadilion Enchants](mods/enchants/README.md) | Keep gear on death, walk on lava and copy books. | `ndln_enchants` |
| [Nadilion XP Storage](mods/xpstorage/README.md) | Save XP, share it and repair Mending gear. | `ndln_xpstorage` |
| [Nadilion Echo Items](mods/echoitems/README.md) | Use echo shards to find players, sounds and ores. | `ndln_echoitems` |
| [Nadilion Decoration](mods/decoration/README.md) | Light up windows and automate water filling. | `ndln_decoration` |
| [Nadilion Farming](mods/farming/README.md) | Grow flowers, spread grass and harvest taller cane. | `ndln_farming` |
| [Nadilion End Phantoms](mods/endphantoms/README.md) | Watch for phantoms over the End islands. | `ndln_endphantoms` |
| [Nadilion Totems](mods/totems/README.md) | Craft totems that work from your inventory. | `ndln_totems` |
| [Nadilion Spawners](mods/spawners/README.md) | Move monster spawners with Silk Touch. | `ndln_spawners` |
| [Nadilion Healing Items](mods/healingitems/README.md) | Grind flowers into healing poultices. | `ndln_healingitems` |
| [Nadilion Soulballs](mods/soulballs/README.md) | Catch mobs, move them or change a spawner. | `ndln_soulballs` |
| [Nadilion Sculk Plus](mods/sculkplus/README.md) | Hunt Sculk Mites before they grow into Walkers. | `ndln_sculkplus` |

[Mod Menu](https://modrinth.com/mod/modmenu) is optional on the client. Select a
Nadilion mod to see its description and open its player guide, source or issue
tracker. Enable library visibility to see NadilionLib.

### Upgrading an existing world

If you’re upgrading from HaskellFam, close Minecraft and back up your world.
Remove the old HaskellFam JAR from the server and each client. **Before you
open the save**, install NadilionLib and every mod that provides content
your world uses.

Each mod split out of HaskellFam uses its Fabric ID as its namespace. For example,
`haskellfam:sink` loads as `ndln_decoration:sink`. Old registry IDs resolve to
the new entries when the owning mod is installed. Saved recipes and advancements
also migrate on load. Vanilla IDs such as `minecraft:recovery_compass` stay the same.

Update custom commands, data packs and resource packs to use the owning mod's
namespace, including tag references and file paths. See the project table above
for the Fabric IDs.

## For developers

The build uses Fabric API `0.170.0+26.3`.

### Set up Java

Run `./jvm.sh` from the repository root before the first build. It downloads the
Adoptium Temurin JDK for the `java_version` in [gradle.properties](gradle.properties),
verifies its SHA-256 and installs it in `.java/jdk-<major>/`. `build.sh` uses this
JDK even when PATH points to another JDK. Your shell and system Java stay unchanged.

- `./jvm.sh show` prints the active path and version. `./jvm.sh home` prints only the path.
- `./jvm.sh update` installs the latest patch for the configured Java version.
- To switch major versions, change `java_version` in the root file and run `./jvm.sh` again.

The scripts target Linux. The JDK installer uses Bash, curl, jq, tar and sha256sum.

`build.sh` defaults `GRADLE_USER_HOME` to this checkout’s ignored `.gradle/`
directory. Gradle caches its distribution, Loom and other dependencies there.
Set `GRADLE_USER_HOME` to use a different cache.

To change Minecraft, Fabric Loader, Loom or Fabric API versions, edit
[gradle.properties](gradle.properties) and run `./build.sh`.

### Build all mods

Run `./build.sh` from the repository root. It takes no arguments and builds
every mod listed in [mods.json](mods.json) in one Gradle invocation. Once all
expected JARs are present in `mods/<suffix>/build/libs/`, the script copies
them to `dist/`. The build requires Bash and jq.

### Manage mod releases

Edit [mods.json](mods.json) to add a mod, change its display name or bump its
release version. Each entry in the `mods` array has a full Fabric `id`, a
display `name` and a numeric `version` string such as `"1.0.0"`.
The optional `depends` array lists required mod IDs. Keep it in sync with
Gradle project dependencies and Fabric metadata. The build script strips
`projectPrefix` from IDs that start with it to find each project directory.

The version determines the JAR filename, its Fabric metadata and the file
deployment selects from `dist/`. After changing `ndln_lib`'s version, rebuild
the gameplay mods to update their minimum library requirement.

### Clean generated files

Run `./clean.sh --dry-run` to list directories and `./clean.sh` to remove them
when no build is running. It covers `build/`, `dist/`, `tmp/`, `temp/`, `.tmp/` and
`.gradle/.tmp/` in the root and each mod. It keeps the JDK, Gradle dependency
caches, sources and game directories. Build again before deploying.

### Add a mod

Each mod lives under `mods/<suffix>/` and has Fabric ID `ndln_<suffix>`.
Java code goes in `com.nadilion.<suffix>`.

1. Choose a lowercase suffix, such as `lantern`. Create `mods/lantern/build.gradle`. The root build applies Loom and names the JAR `ndln_lantern-<version>.jar`. See [Decoration's build](mods/decoration/build.gradle).
2. Add `{ "id": "ndln_lantern", "name": "Nadilion Lantern", "version": "1.0.0", "depends": ["ndln_lib"] }` to the `mods` array in [mods.json](mods.json).
3. Put Java in `src/main/java/com/nadilion/lantern/` and resources in `src/main/resources/` within the mod. Set `id` in `fabric.mod.json` to `ndln_lantern`. Use `${mod_name}` and `${version}` for the display name and release, and `${minecraft_version}`, `${loader_version}` and `${java_version}` for shared versions. See the [library guide](mods/lib/DEVELOPING.md) for NadilionLib.
4. Start `mods/lantern/README.md` from [mod-readme-template.md](mod-readme-template.md). Document what players can do, how to get started and what they need to install.
5. Add a player-facing description, author, square PNG icon and contact links to `fabric.mod.json`. Point the homepage at the mod’s README. Add a short `modmenu.summaryTranslation.ndln_lantern` entry in `assets/ndln_lantern/lang/en_us.json`. See [Mod Menu’s metadata guide](https://modrinth.com/mod/modmenu) for optional badges.
6. Run `./build.sh` and copy the Nadilion Lantern JAR from `dist/` into your test instance’s `mods` folder alongside NadilionLib.

## Household deployment

> [!WARNING]
> We use `deploy.sh` internally for our household’s Prism Launcher instances
> on Linux. **Use it at your own risk on other setups.** It removes older
> JARs and `.jar.bak` files for the mods you select. Back up your instances
> before running it.

The script manages only Nadilion mods listed in [mods.json](mods.json).
Install Fabric API separately and remove any old HaskellFam JAR by hand.

### Select mods

Run `./build.sh` first to populate `dist/`.
Run `./deploy.sh` in a terminal. It takes no arguments and always opens the
deployment menu. All mods start checked, with **Check all / Uncheck all**
highlighted. Press Space to clear the selection.

Move with ↑/↓ or `j`/`k` and press Space to toggle a mod. Press `a` to toggle
all mods from any row. Press Enter to continue or `q` to cancel.

Deployment includes required libraries automatically. It checks the selected
`<modid>-<version>.jar` files in `dist/` before prompting for hosts and ignores
older versions.

### Deploy to Prism Launcher on Linux

After mod selection, the host menu responds to single keys. Press Enter after typing text or choosing a number from a list of 10 or more modpacks.

1. Press `l` to add this machine or `r` to add a remote. For a remote, enter an SSH alias or `user@host` and log in. Discovery starts automatically. If no instances are found, press `s` to skip the host or `m` to enter the absolute path to its instances directory. To add a local search directory, set `PRISM_INSTANCES` before running the script.
2. Choose that host’s modpack by number. Repeat for each machine, then press `d` to review the selections and paths.
3. Ask everyone to close Minecraft before you install the mods. Prism can stay open. Press `r` to refresh statuses, `b` to go back and add hosts, or `q` to cancel.
4. Once every game reports `stopped`, press `y` to install. Keep Minecraft closed on all selected hosts until deployment finishes. The script won’t check again after you confirm.

For each selected mod, the script verifies the staged JAR with SHA-256, installs it and removes the previous versions. It keeps no backup.

The script uses Bash, Linux utilities and local `unzip` and `jq`. Local installs require no SSH. For remotes, OpenSSH handles authentication in your terminal. Each remote needs SFTP for the upload and SSH shell access for discovery, status checks and installation.
