# Changelog

All notable changes, additions, and bug fixes for the mod across Minecraft versions.

---

## Minecraft 1.7.10 (Unofficial Port)

### v1.8.6.3
* **Netherwood sapling:** It can now be grown in the overworld with bone meal, but only while planted on netherrack or soul sand. Natural growth stays restricted to the Nether and the Fallen Sky.
* **Slaughter:** Removed the Diablo scythe from its hand and restored its previous melee damage. Diablo remains the rare drop.
* **Lost Soul.** Restored the original zombie base, melee chase, lift toward elevated targets, slow descent, and fall immunity. A player hit angers Lost Souls within 32 blocks on each axis for about 20 to 40 seconds. The remaining anger survives a save and reload. The base speed stays at 0.5 on the ground and rises to 0.95 during an airborne chase.
* **Lost Soul transmutation.** Right-click with an iron ingot, iron tool, iron sword, or apple to try converting it to its gold equivalent. A successful click converts one item from a stack. The original blast outcomes are back, including the 20% chance of a small blast and the larger blast for unsupported items.
* **Lost Soul effects and loot.** Restored the two smoke particles per tick, fire crackle, ghast and enderman sounds, gunpowder, rare gold drops, and 1 to 5 XP. Looting can yield a ghast tear.

### v1.8.6.2
* **Crafting:** Added the missing recipes for Netherwood Stairs, Netherwood Slab and Obsidian Slab.
* **Localization:** Fixed the Netherwood Door showing its raw `item.mnc_...` key instead of a readable name.
* **Slaughter:** The boss now carries its Diablo scythe in hand again, and its melee attack is back to the original 10 hearts.
* **Lost Soul:** Reworked the flying AI so it actually chases and hits its target instead of slowly drifting upward and ignoring the player.
* **Slabs:** Glowstone, obsidian and netherwood slabs can now be placed on the ceiling, and two matching slabs form a proper double slab. Breaking a double slab returns two slabs instead of turning it into the full source block.
* **Fences and gates:** The mod's fences and gates now connect to vanilla fences, and vanilla fences connect back to them. Recipes that call for a nether brick fence now use the vanilla one.

### v1.8.6.1
* **1.7.10 port:** The mod now runs on Minecraft 1.7.10 with Forge. Item and block IDs moved to string registries, and the missing item, block, entity, renderer, packet and world-generation classes were rebuilt for the new API.
* **Gear repair:** Nether, glowstone, Diablo and Plumbum tools, weapons and armour can be repaired on an anvil with the material used to craft them. Custom `EnumHelper` materials were returning no repair item in 1.7.10.
* **Ore Dictionary:** Added ore dictionary entries for the mod's ingots, ores, storage blocks, fire gem and nether sticks so other mods can use them in recipes and processing.
* **Enchanting:** Diablo and the Gravitation Pickaxe now have a real enchantability value, the Nether Bow is a proper `ItemBow` (so it can receive bow enchantments), and hoes report their material's enchantability.
* **Armour and mob visuals:** Worn armour uses the mod's own texture layers again, and the mob models and textures were restored to their 1.6.4 proportions.
* **World generation and mobs:** Restored the nether fire/dead trees, mazes, dungeons, volcanoes, Plumbum generation in the Fallen Sky, and the Blackstone biome spawns. The Glowstone Sword's lightning attack and the Plumbum Hammer's poison effect work again.
* **Language and achievements:** Added the missing block, item, entity and achievement names.

---

## Minecraft 1.6.4

### v1.8.6
* **Compatibility:** Updated to Minecraft 1.6.4.
* **Balance:** Nerfed Diablo and the Slaughter.

---

## Minecraft 1.6.2

### v1.8.5
* **Added:** Rare chance that hitting an IcePigman on "Hard" difficulty causes it to summon a thunderbolt with its Glowstone Sword.
* **Fixed:** Bug where IcePigmen were not holding Glowstone Swords.

### v1.8.4
* **Compatibility:** Updated to Minecraft 1.6.2.
* **Added:** Sound effects triggered on earning achievements.
* **World Gen:** Made Mazes rarer again.
* **Fixed:**
  * Achievement crash/tracking bug.
  * Spelling errors (e.g., `ignot` $\rightarrow$ `ingot`).
  * Minor miscellaneous bugs.

---

## Minecraft 1.6.1

### v1.8.3
* **Compatibility:** Updated to Minecraft 1.6.1.
* **Added:** Donator system.
* **Added:** Internal code preparations for the upcoming Boss & Dungeon update.
* **World Gen:** Blackstone and HellPilz biomes are now more rare.
* **Fixed:** Minor miscellaneous bugs.

---

## Minecraft 1.5.2

### v1.8.2
* **Compatibility:** Updated to Minecraft 1.5.2.
* **Fixed:** Bug where Ice-Pigmen spawned during the day and burned to death immediately.

---

## Minecraft 1.5.1

### v1.8 (Hotfix)
* **Configuration:** Renamed the config file to resolve crashes when running alongside the *More Health Enchanted* mod.
* **Configuration:** Added config options to prevent crashes related to achievements.

### v1.8
* **Compatibility:** Updated to Minecraft 1.5.1.
* **World / Save Migration:** Changed the dimension save folder. *(Note: If updating an existing `FallenSky` world, you must rename the save folder—see FAQ).*
* **Added:** Hell-Mushrooms can now be grown using bonemeal.
* **Changed:**
  * Reworked Giant Mushroom planting mechanics (Diablo).
  * Reduced Nether Armor protection values.
  * Updated crafting recipe for Nether Ingot.
  * Updated crafting recipe for Epic Nether Ingot.
  * Updated crafting recipe for Epic Nether Block.
* **Fixed:** Bug where the Plumbum Hammer was uncraftable.

---

## Minecraft 1.4.7

### v1.6a
* **Added:** Full multiplayer support!
* **Added:** Dimension: **"Fallen Sky"** (along with Portal Block).
* **Added:** Mob: **Harpyen**.
* **Added:** Plumbum Ore, Ingots, and Plumbum Hammer.
* **Added:** Dead Stone, Dead Dirt, Dead Grass, and Smog.
* **Changed:** Statues can now be placed with custom rotation.
* **Removed:** Nether Brick Slab (now a vanilla feature).

### v1.6
* **Compatibility:** Updated to Minecraft 1.4.7 and new package structure.
* **Added:** mcmod.info metadata and mod logo.
* **Added:** Huge Fire Trees in the Nether (Fire-Log, Fire-Leaves, Fire Tree Sapling).
* **Added:** Nether Wood types, Nether Doors, Nether Fences, and Fence Gates.
* **Added:** Wall variants for each new fence type.
* **Added:** Slab stacking support.

---

## Minecraft 1.4.5

### v1.3
* **Compatibility:** Updated to Minecraft 1.4.5.
* **Fixed:** Bug in Hell Mushroom farming *(special thanks to Alien_Substance for reporting)*.

---

## Minecraft 1.4.2

### Mod 2.0
* **Added:** Dynamically generated Mazes in the Nether containing traps, chests, mob spawners, and more *(rarity configurable via config file)*.
* **Added:** Fake TNT for maze traps.
* **Added:** Nether Slime (functions similarly to lava; adds color variation to the Nether).
* **Added:** Nether Bucket (obtainable in dungeons only).
* **Changed / Balance:**
  * Completely overhauled Mud Lake generation.
  * Added a small cooldown to the Nether Bow.
  * Nether Bow now has a durability of 3,000 uses.
  * Very small chance for Nether Arrows to break on entity/block impact.
* **Removed:** Aeroclouds.
* **Fixed:**
  * Bug where the Glowstone Sword thunderbolt dealt no damage.
  * General bug fixes.

### Mod Version R1
* **Engine:** Migrated to Minecraft Forge.
* **Localization:** Added German language support.
* **Configuration:** Added block and item ID property configuration files.
* **Added:** Biome: **IceHell**.
* **Added:** Mobs: **IceGhost** and **IcePigman**.
* **Added:** Obsidian Slabs.
* **Added:** Giant Nether Mushrooms generating naturally in the Nether.
* **Added:** Bonemeal support to advance Nether Mushrooms to stage two.
* **Changed:** Updated spawn egg handling and recipes.
* **Changed:** Nether fences now properly connect to Nether Brick fence gates.
* **Fixed:** Spawn egg bugs.

---

## Minecraft 1.3.2

### Mod Release 3
* **Added:** Obsidian Fences, Obsidian Gates, and Obsidian Stairs (blast-resistant).
* **Added:** Glowstone Sword ability: shoot lightning bolts.
* **Added:** Hell Altar *(preliminary release without working GUI)*.
* **Added:** Aeroclouds *(experimental fun feature inspired by the Aether mod)*.
* **Added:** Epic Nether Block and Fire Gem.
* **Added:** Nether Bow and Nether Arrows (flaming shots).
* **Added:** Growing Glowstone mechanic.
* **Added:** Statue *(Creative mode only; future functionality planned)*.
* **Added:** Enchanted Soul Sand *(Creative mode only; boosts player speed; will tie into the Hell Altar in future updates)*.
* **Changed:** Updated crafting recipe for the Glowstone Sword.
* **Fixed:** Item naming and armor texture rendering bugs.

### v1.3 (R2)
* **Balance:** Lowered the Nether Dungeon spawn rate.

### v1.3
* **Compatibility:** Updated to Minecraft 1.3.2.
* **Project:** Renamed project to **"The Ultimate Nether Mod"** and migrated to a new hosting site.
* **Added:** Nether Dungeons.
* **Added:** Mob: **The Slaughterer**.
* **Fixed:** General bug fixes.

---

## Minecraft 1.2.5

### v1.2
* **Added:** Glowstone Armor and Weapons.
* **Added:** Feature / Area: **The Abyss**.
* **Added:** Mob: **Lost Soul**.
* **Added:** Hidden Doors.
* **Fixed:** General bug fixes.

### v1.1
* **Added:** Glowstone Fences, Gates, Stairs, Doors, and Trapdoors (along with matching Nether Brick variants).
* **Added:** Nether Mushroom can now be used as furnace fuel.
* **Compatibility:** Added support for currently installed texture packs.

### v1.0
* **Initial Release.**
