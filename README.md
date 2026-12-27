# HaskellFam

A Fabric mod for Minecraft Java Edition 26.3 and Fabric Loader 0.19.5 or newer.

- Glowstone drops 3–12 dust, lapis ore drops 4–27 lapis lazuli, and redstone ore drops 4–15 redstone dust. Deepslate ores use the same ranges. Each Fortune level adds a roll and the highest roll wins. Silk Touch drops the block.
- Craft Glowstone with nine glowstone dust. Craft one Glowstone Glass with a glass block in the center, four glowstone dust around it, and planks in the corners. Its wooden frame surrounds transparent amber glass. It emits light level 15 and drops itself with Silk Touch.
- Cows drop 2–5 leather, with 3 and 4 most common. Looting adds its usual bonus.
- Sulfur cubes drop 0–2 slimeballs and 1–2 sulfur when killed without splitting.
- Monster spawners drop one echo shard when mined with a pickaxe. A Silk Touch pickaxe drops the spawner itself and keeps its mob type when placed again. The item tooltip shows which mob it contains. A plain spawner item starts with a Zombie.
- All sculk shriekers can summon Wardens, including those placed by players or grown by sculk catalysts. The usual warning levels, cooldowns, difficulty, and Warden spawning game rule still apply.
- When a sculk catalyst absorbs XP from a death, it tries to spawn 1–3 blind Sculk Mites nearby, even if no blocks convert. Blooms without XP spawn no mites. Mites need room and monster spawning must be enabled. They investigate vibrations within 12 blocks, flee player sounds within 5 blocks, and burrow into nearby sculk when idle. Sneak to pass them quietly.
- Sculk Mites absorb loose XP and the souls of dying mobs within 5 blocks. Their cyan markings brighten as they feed. When killed by a player, they drop only the XP they have absorbed. Nearby mites and catalysts can claim that XP. At 5 XP, a mite with enough room grows into a Sculk Walker.
- Sculk Walkers emerge with a roar and a burst of sculk souls. They hunt players even in daylight, climb walls, have 36 health and 10 armor, and deal 5 base damage. Each drops 1–3 Sculk Chitin.
- Find the Sculk Mite and Sculk Walker spawn eggs in the Creative Spawn Eggs tab or by searching JEI.
- The Echo Compass replaces the Recovery Compass, including existing ones. Surround a compass with eight echo shards to craft it. Hold it in either hand to see glowing outlines through walls around other players carrying one anywhere in their inventory. Only holders see these outlines, within normal player tracking range.
- Craft an Echo Tuner with echo shards in both top corners, a diamond in the center, and Sculk Chitin to its left, right, and below. Right-click ore, including modded blocks tagged `c:ores`, to highlight the clicked block and all matching ore in loaded chunks within 64 blocks, including other host stones. The cyan overlay shows through walls and becomes more transparent with distance from the clicked block. All highlights fade in together over one second, hold for three seconds, then fade out over three seconds. The tuner has 128 durability, a two-second cooldown, and accepts Unbreaking but rejects Mending.
- Make each Echo Lens with eight echo shards around a glass block. For Echo Glasses, use the iron helmet pattern with Echo Lenses in the two top corners. Equip the glasses in the helmet slot for stronger Blindness and expanding radial pulses at sound sources within 32 blocks, even through walls.
- Craft an XP Gem with echo shards in the four corners, a diamond in the center, and a gold ingot in the top center. Sneak-use to store 5 XP points or use to withdraw them. Hold use to repeat every 5 ticks, or every tick after five seconds. Changing sneak mode ends the hold until you release and press use again. Each gem holds up to 50,000 XP points and shows its fill bar even when empty.
- Craft an XP Obelisk with echo shards at the top center and center, a sculk catalyst at the bottom center, and Sculk Chitin in the four remaining slots of the bottom two rows. Insert an XP Gem to store or withdraw levels. The inserted gem floats and spins above the obelisk amid enchanting glyphs. It stays in the obelisk until removed and drops when the block breaks.
- The obelisk displays the gem's XP and equivalent level from zero. Enter a level count to change your own level by that amount. Hover over Deposit or Withdraw to check the point cost. Deposit All and Withdraw All include partial levels and respect the gem's capacity. Repair All spends one gem XP per two durability, rounded up per damaged Mending item, including armor and offhand gear.
- Left-click another player with the XP Gem to give them 5 XP and play the XP pickup sound without dealing damage or knockback.
- Fishing bites take 3–12 seconds after the bobber settles with open sky, no rain, and no Lure. Under cover, the countdown advances on 75% of ticks and speeds up as needed to meet a 15-second cap. Each catch drops 8–16 one-point XP orbs.
- Bows with Infinity shoot regular arrows without carrying ammo. Use a bow without Infinity to shoot tipped or spectral arrows.
- Craft a Trident with prismarine shards in the top-middle, top-right, and middle-right slots, and breeze rods in the center and bottom-left slots.
- Lava Walker I–II is available from the enchanting table for boots and is incompatible with Frost Walker. It protects you from magma block damage and turns exposed lava source blocks into temporary magma as you walk. The magma ages back into lava after you leave its range, using Frost Walker's tick delays.
- Protection V can roll at a level-30 enchanting table. Combine two Protection IV books or compatible armor pieces at an anvil to make Protection V.
- Looting V can roll at a level-30 enchanting table. Combine two Looting IV books or compatible weapons at an anvil to make Looting V.
- Soul Harvester I–IV is available from the enchanting table for swords, axes, spears, and tridents. With an enchanted weapon in your main hand, each mob kill has a 25%, 50%, 75%, or 100% chance to drop a bonus equal to its normal XP. The bonus drops as orbs that can repair gear with Mending. Soul Harvester is incompatible with Looting.
- Dropped enchanted gear and books survive lava and explosions.
- Sugar cane naturally grows up to five blocks tall.
- Sulfur fuels 5 brewing batches per item at normal speed. Blaze powder fuels 20.
- Endermen drop one or two ender pearls with equal odds. Looting adds the vanilla bonus of up to one extra pearl per level.
- Craft one Eye of Ender with an ender pearl in the center and blaze powder in all four corners. Place an echo shard above the pearl, prismarine crystals to its right, a nether star below it, and a creaking heart to its left.
- Phantoms roam the skies above End islands alone or in pairs. They spawn alongside other monsters regardless of when you last slept. Overworld spawning is unchanged.
- Soulbound keeps enchanted tools, weapons, armor, and Traveler's Backpacks through death. It appears in bold aqua in item tooltips and gives enchanted books a distinct cover. Find Soulbound books in loot that offers Mending books or enchant a plain book at an enchanting table, then apply it to gear at an anvil. Soulbound is incompatible with Curse of Binding and Curse of Vanishing.
- With BetterEnd installed, infuse a plain book with an Enchanted Petal to the north, a Totem of Undying to the south, an Echo Shard on each east and west pedestal, and lapis lazuli on all four diagonals to get a Soulbound book.
- To make a Cold Soulball Core, place soul sand in the center, lapis lazuli directly above and below it, and gold nuggets in the other six slots. Smelt or blast it into a Fused Soulball Core. To make a Soulball, place the fused core in the center, redstone dust directly to its left and right, and iron nuggets in the other six slots.
- Throw an empty Soulball at a mob to pull it toward the ball and attempt a capture. Soulballs pass through players. Attempts count as hits from the thrower without dealing damage, so mobs that break free can retaliate or flee as usual. At full health, standard mobs have a 10% capture chance and easy mobs have a 50% chance. Both reach 100% at 10% health or below.
- A capture drops a non-stackable `Captured <name>` ball. Throw it at a block to release the mob at full health with its previous aggression cleared. Naturally hostile mobs still behave as usual. Misses, failed captures, and successful releases consume the thrown ball.
- Right-click a monster spawner with a filled Soulball to spend the ball and set the spawner to the captured mob's type.
- Data packs can extend the `haskellfam:soulball_blacklist` entity type tag, which blocks the Ender Dragon, Wither, and Warden, and the `haskellfam:soulball_easy_capture` tag, which includes farm animals, most fish, frogs, horses, and passive Naturalist wildlife such as deer, ducks, and capybaras.
- A stonecutter turns cobblestone into gravel, gravel into sand, and cobbled deepslate into flint. Each recipe uses one block and yields one item.
- Craft a Mortar & Pestle by placing granite, andesite, or diorite in the four slots around the center of a crafting table. Combine it with a magma block and a milk bucket in any order to get four magma cream and an empty bucket. Each batch uses one of the mortar's 256 durability points.
- Grind any small flower with the Mortar & Pestle to make Herbal Powder. Grind a poisonous potato with an empty glass bottle to make Rubbing Alcohol. Both recipes use one durability point and return the mortar until it breaks. Drinking Rubbing Alcohol deals one heart of damage and causes one minute of Nausea.
- Craft one poisonous potato from one potato and one spider eye in any arrangement.
- Craft one Budding Amethyst block from one Block of Amethyst and one ghast tear in any arrangement.
- Craft one Crying Obsidian from one obsidian and one ghast tear in any arrangement.
- Craft an Uncharged Totem of Undying with emeralds in the top corners, gold ingots above, below, and on both sides of a central echo shard. Surround the uncharged totem with eight lapis lazuli to craft a Totem of Undying.
- Totems of Undying stack up to 16. When a hit would kill you, one totem activates from your main hand, offhand, hotbar, or main inventory, in that order.
- Craft a Poultice with paper and one Herbal Powder, a Honey Poultice with paper, two Herbal Powder, and a honey bottle, or a Disinfecting Poultice with paper, three Herbal Powder, a honey bottle, and Rubbing Alcohol. Crafting returns an empty bottle for each bottled ingredient. Hold use for two seconds to heal 2, 6, or 10 hearts, respectively.
- Craft a Sink with full Bricks blocks down both outside columns, a copper ingot in the top-middle slot, and water buckets in the center and bottom-middle slots. Right-click the Sink to open its menu, or right-click with an empty bucket or glass bottle to fill it directly. The input slot fills one container per second. Hoppers can feed it from above or behind and collect from below. Dispensers facing the Sink can also fill empty buckets.
- Craft one Wildflower Seed from any four small flowers in any arrangement. Plant it on farmland and harvest the mature Wildflowers for one to three random small flowers and wheat-style seed drops, including the Fortune bonus.
- Craft one Grass Seed packet from one dirt block and three wheat seeds in any arrangement. Right-click dirt with the packet to turn it into a grass block.
- Craft one Glow Ink Sac by surrounding a regular ink sac with eight glowstone dust.
- Craft Magic Ink by placing a glow ink sac in the center of a crafting table with one lapis lazuli on each side. Combine one Magic Ink, one enchanted book, and one regular book in any arrangement to copy the enchanted book. The original stays in the grid, and the recipe uses up the ink and the regular book.
- With Farmer's Delight Refabricated installed, three wheat and one egg make four Wheat Dough. The wheat-and-water-bucket recipe is disabled.

## Install

Put `haskellfam-1.16.2.jar` in your Fabric instance's `mods` folder for singleplayer, or the server's `mods` folder for multiplayer. The JAR includes the Fabric API modules it needs.

For multiplayer, install the mod on the server and each client. Echo Glasses use a custom item and client-side sound visuals.

## Deploy to Prism Launcher on Linux

Run `./deploy.sh` after building. It uses the JAR in `build/libs/` matching the version in `build.gradle`. Menu keys work immediately. Press Enter after typing text or choosing a number from a list of 10 or more modpacks.

1. Press `l` to add this machine or `r` to add a remote. For a remote, enter an SSH alias or `user@host` and log in. Discovery starts automatically. If no instances are found, press `s` to skip the host or `m` to enter the absolute path to its instances directory. To add a local search directory, set `PRISM_INSTANCES` before running the script.
2. Choose that host’s modpack by number. Repeat for each machine, then press `d` to review the selections and paths.
3. Coordinate closing Minecraft with everyone before installing. Prism can stay open. Press `r` to refresh statuses, `b` to go back and add hosts, or `q` to cancel.
4. Once every game reports `stopped`, press `y` to install. Keep Minecraft closed on all selected hosts until deployment finishes. The script does not recheck after confirmation. The script verifies each staged JAR with SHA-256, replaces the installed version and removes old HaskellFam JARs and `.jar.bak` files. It keeps no backup.

The script uses Bash, Linux utilities and local `unzip`. Local installs require no SSH. For remotes, OpenSSH handles authentication in your terminal. Each remote needs SFTP for the upload and SSH shell access for discovery, status checks and installation.

## Build

Run `./gradlew build` with JDK 25. On Windows, run `gradlew.bat build`. The mod JAR is in `build/libs/`.
