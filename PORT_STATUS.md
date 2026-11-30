# PORT STATUS — Ultimate Nether Mod 1.6.4 → Forge 1.7.10

**Status:** **PORT COMPLETE & BUILD SUCCESSFUL** (2026-11-10)
- `compileJava`: **0 errors**
- `./gradlew build --no-daemon`: **BUILD SUCCESSFUL**
- Final reobfuscated deliverable: `build/libs/UltimateNetherMod-1.8.6.jar` (421 KB, verified with `unzip -l` and `javap` SRG reobfuscation check).

---

## 1. Deliverables
- **Reobfuscated Production Jar:** `build/libs/UltimateNetherMod-1.8.6.jar`
- **Dev Jar (deobf names):** `build/libs/UltimateNetherMod-1.8.6-dev.jar`
- **Sources Jar:** `build/libs/UltimateNetherMod-1.8.6-sources.jar`

---

## 2. Toolchain
- **Gradle:** 7.4.2 wrapper
- **ForgeGradle:** patched `com.anatawa12.forge:ForgeGradle:1.2-1.1.2-SNAPSHOT` in `~/.m2/repository` (fixes JDK zlib compressed size bug during `applyBinPatches`)
- **JDK:** OpenJDK 8 (`/usr/lib/jvm/java-8-openjdk`)
- **Forge Target:** `1.7.10-10.13.4.1614-1.7.10`

---

## 3. Scope of Port & Architecture Changes

### A. Missing Class Reconstruction (~54 classes)
- **`code/Oneric/MNC/item/` (21 classes):** `MNCItem`, `MNCItem_uncommon`, `MNCItem_rare`, `MNCItem_epic`, `MNCItemSword`, `MNCItemPickaxe`, `MNCItemSpade`, `MNCItemAxe`, `MNCItemHoe`, `MNCItemArmor`, `MNCItemSeeds`, `ItemFoodHellPilz`, `ItemGG`, `ItemDoor_MNC`, `ItemDoor_MNC_Hidden`, `ItemNetherArrow`, `ItemNetherBow`, `ItemNetherBucket`, `ItemDreizack`, `ItemPlumbumHammer`, `ItemPickaxeGrav`.
- **`code/Oneric/MNC/packets/` (5 classes):** `MNCNetwork` (`SimpleNetworkWrapper` channel `onerics_mnc`), `DonatorMessage` + Handler, `ThunderMessage` + Handler, `DonatorPacketSender`, `PacketDispatcher`.
- **`code/Oneric/MNC/world/gen/` (5 classes):** `WorldGenFireTree`, `WorldGenDeadTree`, `WorldGenClouds`, `WorldGenMineableMadness`, `MNCWorldGen` (`IWorldGenerator`).
- **`code/Oneric/MNC/entity/`:** `IBoss`, `EnumBoss`, `EntitySlaughter`, `EntityLostSoul`, `EntityIceGhost`, `EntityIcePigman`, `EntityNetherArrow`, `EntityDaemonLord`, `EntityHellStature`.
- **`code/Oneric/MNC/entity/model/` (5 classes):** `ModelSlaughter`, `ModelLostSoul`, `ModelIceGhost`, `ModelDaemonLord`, `ModelFeuerBall`.
- **`code/Oneric/MNC/entity/render/` (6 classes):** `RenderSlaughter`, `RenderLostSoul`, `RenderIceGhost`, `RenderMNCBiped`, `RenderHarpye`, `RenderFeuerBall`.

### B. Original 100 Source Files Ported
1. **Dimensions:**
   - `WorldTypeCrazy`: 1.7.10 WorldType constructor (`super("CRAZY")`).
   - `WorldChunkManagerCrazy`: Replaced removed `getTemperatures` with `getBiomesForGeneration`.
   - `BiomeGenCrazy`: Top/filler blocks converted to `Block`.
   - `TeleporterCrazy`: Cleaned inner PortalPosition allocation, `Blocks.air`, `getBlock(...).getMaterial()`.
   - `ChunkProviderCrazy`: Replaced `byte[]` arrays with `Block[]` (32768 elements), removed all `Aether*` dependencies, implemented complete 1.7.10 `IChunkProvider` (`func_147416_a`, etc.).
2. **Central Orchestration & Mod Lifecycle:**
   - `mod_netherbr`: Removed `@NetworkMod`, migrated to `@Mod.EventHandler`, initialized `MNCNetwork`, registered buses on `FMLCommonHandler.instance().bus()` and `MinecraftForge.EVENT_BUS`, removed hardcoded item/block IDs.
   - `MNCBlocks`: Replaced all constructor invocations to 1.7.10 signatures without numeric block IDs; registered all blocks via `GameRegistry.registerBlock(block, name)` and `GameRegistry.registerBlock(block, ItemBlock.class, name)`; stripped old `LanguageRegistry` calls.
   - `MNCItems`: Registered items with `GameRegistry.registerItem(item, name)`.
   - `MNCEntities`: Registered mod and global entities via `EntityRegistry`.
   - `MNCPlayerTracker` / `MNCConectionHandler`: Rewritten using `@SubscribeEvent` on `FMLCommonHandler.instance().bus()` / `cpw.mods.fml.common.gameevent.PlayerEvent`.
   - `MNCTickHandler`: Rewritten using `TickEvent.ClientTickEvent` and `RenderTickEvent`.
   - `MNCEvent`: Updated `@SubscribeEvent`, lowercase `event.x, event.y, event.z`.
   - `ClientProxyMNC`: Gutted RenderPlayerAPI; registered client renderers, keybindings, and ticks.
3. **Block Subsystem:**
   - Stripped `int id` parameters from all `Block` constructors (`super(Material)` or specific sub-signatures).
   - `MNCBlockFlowing` and `MNCBlockStationary`: Rewritten extending `net.minecraft.block.BlockLiquid` with proper `MNCBlocks.SchleimStill` / `MNCBlocks.SchleimFliess` references.
   - `BlockHellPilz`: Converted to extend `BlockBush`, properly overriding `canPlaceBlockOn`, `canBlockStay`, `canPlaceBlockAt`, and `getItemDropped`.
   - `BlockDeadGrass`: Implemented 1.7.10 `updateTick`, `getItemDropped`, and side-specific `getIcon`.
   - `BlockNetherGold`, `BlockPilz`, `BlackStone`: Fixed `isNormalCube` override (non-static) and `getItemDropped`.
   - `BlockNetherTNT`: Fixed `onNeighborBlockChange(World, int, int, int, Block)`, gravel icon delegation.
   - `BlockPentagram`: ITileEntityProvider `createNewTileEntity(World, int)`, container item drops.
   - `BlockStature`: `createNewTileEntity(World, int)`, `onBlockPlacedBy` using `MathHelper.floor_double`.
   - `BlockFireLeaf`: Implemented 1.7.10 `IShearable` with `IBlockAccess`.
   - `BlockFireLog`: Implemented `canSustainLeaves(IBlockAccess, int, int, int)`.
   - `ItemBlockDungeon` & `ItemBlockStature`: Constructors `super(Block)` and `getUnlocalizedName(ItemStack)`.
4. **Lang & Assets:**
   - `en_US.lang` and `de_DE.lang`: Added all block `tile.*.name` entries and entity `entity.*.name` entries. Converted to clean UTF-8 text with LF line endings.

---

## 4. Build Commands
```bash
cd /home/gabriel/projects/UNM_1.6.4
JAVA_HOME=/usr/lib/jvm/java-8-openjdk ./gradlew clean compileJava --no-daemon
JAVA_HOME=/usr/lib/jvm/java-8-openjdk ./gradlew build --no-daemon
```

---

## 5. Review & In-Game Bug Fixes (Forge 10.13.4.1614)

### 1. Bow Missing Texture & Mechanics
- **Issue:** Bow was ported as vanilla `ItemBow` expecting nonexistent pulling stage textures, and required standard arrows.
- **Fix:** Switched `ItemNetherBow` to extend `MNCItem_rare` (like authentic 1.6.4); fires rapid Nether arrows instantly on right-click with 16-tick cooldown; uses `mnc_NBow.png` directly; `EntityNetherArrow` ported as `EntityThrowable` with 10 damage, fire infliction, and `RenderSnowball(MNCItems.NArrow)`.

### 2. Mob Models and Distorted Textures
- **Issue:** Stub models were generated with 64x64 dimensions and humanoid legs, causing the original 64x32 textures to map distortedly with half UV coordinates.
- **Fix:** Restored authentic models matching 1.6.4:
  - `ModelSlaughter` (64x32 floating torso + hood + arms)
  - `ModelLostSoul` (64x32 floating ghost with sinusoidal animated tail)
  - `ModelIceGhost` (64x32 rotating smoke columns and floating ice particles)
  - `ModelDaemonLord` (64x32 biped with dual horns and flapping animated wings)
  - `ModelHarpye` (64x64 winged harpy with 1.5x scale)
  - `ModelFeuerBall` (64x32 rotated particle ball)
  - Restored full boss logic in `EntityDaemonLord` (constructors, sleep/wake, door locking/unlocking, fireball spawning, lightning attacks).

### 3. Plumbum Hammer Tab & Weapon Stats
- **Issue:** Classified under Tools tab without weapon statistics.
- **Fix:** Moved `hammerPlumbum` to `CreativeTabs.tabCombat`, added sword blocking action (`EnumAction.block`), +2.0F attack damage attribute, and high-amplifier poison effect on hit.

### 4. Glowstone Sword Lightning Mechanic
- **Issue:** Right-click lightning strike raytrace was missing.
- **Fix:** Added `thunder` flag to `MNCItemSword` (enabled for `GlowSword`); right-clicking raytraces up to 200 blocks away, triggers lightning bolt, plays thunder and explosion audio, and inflicts item durability damage.

### 5. Nether Worldgen & Trees
- **Issue:** Worldgen features and structures were absent; FireTree was an incomplete vertical column.
- **Fix:** Ported complete branching worldgen tree algorithms and all 17 structure generators from 1.6.4 decompiled source:
  - `WorldGenFireTree`: Authentic multi-branching canopy placing `FireLog` and `FireLeaf` on netherrack, soul sand, dead grass, and dead dirt.
  - `WorldGenDeadTree`: Authentic branching dead tree placing `FireLog`.
  - `WorldGenNether`: Nether gold ore vein cluster generator.
  - `WorldGenPilz`: Nether mushroom cluster generator.
  - `WorldGenMudLake`: Mud lake generation on surface/nether.
  - `WorldGenLache`: Flowing slime puddle generator in nether rack cavities.
  - `WorldGenDungeon_Nether` & `WorldGenMaze`: Complete nether brick maze dungeon system with 8 maze tile generators (`MazeBoden`, `MazeTrap`, `MazeKreuzung`, `MazeAbbiegung`, `Maze3Ausg1`, `MazeNormal`, `MazeMiddle`, `MazeAll`).
  - `DungeonGenDaemon`: Nether boss dungeon enclosing `EntityDaemonLord`.
  - `WorldGenVulcan`: Nether volcano generator.
  - Registered all structures in `MNCWorldGen` (`IWorldGenerator`).

### 6. Nether Slime Fluid Flow & Bucket
- **Issue:** Liquid froze immediately into static block and bucket placed stationary liquid.
- **Fix:** Implemented liquid spreading algorithm in `MNCBlockFlowing`; registered `NBucketFull` with `MNCBlocks.SchleimFliess` so placing slime schedules ticks and flows outward; `MNCBlockStationary` converts to flowing on neighbor change.

### 7. Nether Mushroom Planting & Drops
- **Issue:** Could not be planted on netherrack or blackstone due to vanilla farmland checks; dropped incorrect items.
- **Fix:** `MNCItemSeeds` and `BlockHellPilz` configured with `EnumPlantType.Nether`, allowing planting on `Blocks.netherrack` and `MNCBlocks.BlackStone`; drops `MNCItems.HellPilz` at maturity stage 7; `ItemFoodHellPilz` provides authentic fire resistance potion buff.

---

## 6. Follow-up In-Game Fixes (2026-11-11)

### 1. Blackstone Biome Hostile Spawns
- **Issue:** The Blackstone biome never produced Slaughters and Magma Cubes reliably.
- **Fix:**
  - `biome_Blackstone` registered `EntityLostSoul` and `EntitySlaughter` in `spawnableCreatureList`, which is the *passive* list in 1.7.10. Moved both to `spawnableMonsterList`; Magma Cube stays in the monster list.
  - `BlackStone.onEntityCollidedWithBlock` damaged every non-exempt entity each tick, killing Magma Cubes before they could establish themselves. Added `EntityMagmaCube` to the exemption list alongside `EntitySlaughter`, `EntityLostSoul`, and `EntityPigZombie`.

### 2. Worn Armor Missing Texture
- **Issue:** Armor rendered as the white/missing texture.
- **Cause:** 1.7.10 resolves worn armor through `Item#getArmorTexture(...)`, whose default fallback uses the `minecraft` domain. The reconstructed `MNCItemArmor` did not override it, so `onerics_mnc:textures/models/armor/*` was never used.
- **Fix:** `MNCItemArmor` now overrides `getArmorTexture` and returns the correct `onerics_mnc:textures/models/armor/nether_*.png` / `glowstone_*.png` layer, using `_2` for the leggings slot.

### 3. Achievement Names Showing Raw Keys
- **Issue:** Achievement popups/tooltips displayed `achievement.enterTheNether` and `achievement.enterTheFallenSky`.
- **Fix:** Added the missing localization keys (display name and `.desc`) to `en_US.lang` and `de_DE.lang`, so only the readable achievement name is shown.

### 4. Plumbum Ore in the Nether/Overworld
- **Issue:** `MNCWorldGen` injected Plumbum veins into the Nether (netherrack) and the overworld (stone), despite the ore being a Fallen Sky feature.
- **Fix:** Removed both `WorldGenMinable(orePlumbum, ...)` loops from `MNCWorldGen`. Plumbum now generates only through `ChunkProviderCrazy` (Fallen Sky dimension).

### Build
- `JAVA_HOME=/usr/lib/jvm/java-8-openjdk ./gradlew build --no-daemon` → **BUILD SUCCESSFUL**
- Deliverable rebuilt: `build/libs/UltimateNetherMod-1.8.6.jar`

---

## 7. Gear Compatibility Fixes (Anvil Repair, Ore Dictionary, Enchanting)

### 1. Custom Gear Could Not Be Repaired on the Anvil
- **Issue:** Nether, Epic Nether, Glowstone, Diablo and Plumbum gear could not be repaired with the ingot/material used to craft it.
- **Cause:** In 1.7.10 the anvil asks `Item#getIsRepairable(...)`, which vanilla `ItemTool`/`ItemSword`/`ItemArmor` implement through `ToolMaterial#func_150995_f()` / `ArmorMaterial#func_151685_b()`. Those methods only know the five vanilla materials and return `null` for every material created with `EnumHelper`.
- **Fix:** Added `MNCRepair`, mapping each custom material to its crafting material, and overrode `getIsRepairable` on `MNCItemSword`, `MNCItemPickaxe`, `MNCItemSpade`, `MNCItemAxe`, `MNCItemHoe`, `MNCItemArmor`, `ItemDreizack`, `ItemPickaxeGrav`, `ItemPlumbumHammer` and `ItemNetherBow`:
  - Epic Nether / Gravity gear → Epic Nether Ingot
  - Glowstone gear → Glowstone block
  - Diablo → Fire Gem
  - Plumbum Hammer / Nether Bow → Plumbum Ingot / Fire Gem respectively

### 2. Ingots Were Invisible to Other Mods
- **Issue:** Other mods did not recognize the mod's ingots/ores/blocks because they were not in the Forge Ore Dictionary.
- **Fix:** Added `MNCOreDictionary`, registering:
  - `ingotNether`, `ingotEpicNether`
  - `ingotLead`, `ingotPlumbum`
  - `gemFire`, `stickWood`, `stickNether`
  - `oreGold`, `oreLead`, `orePlumbum`
  - `blockNether`, `blockEpicNether`

### 3. Enchantment Table Compatibility
- **Issue:** Diablo and the Gravity Pickaxe had enchantability `0`, so the table always offered level 0; the Nether Bow was not an `ItemBow`, so bow enchantments were impossible; hoes reported no enchantability.
- **Fix:**
  - Diablo and Gravity Pickaxe materials now use enchantability `10`.
  - `ItemNetherBow` now extends `ItemBow` (so `EnumEnchantmentType.bow` accepts it) while reusing the single `mnc_NBow.png` texture for all pull stages.
  - `MNCItemHoe` now reports its material's enchantability.
- **Result:** All swords/tools/armour and the bow can roll their normal enchantment types at the enchantment table.

### Build
- `JAVA_HOME=/usr/lib/jvm/java-8-openjdk ./gradlew build --no-daemon` → **BUILD SUCCESSFUL**
- Deliverable rebuilt: `build/libs/UltimateNetherMod-1.8.6.jar`
