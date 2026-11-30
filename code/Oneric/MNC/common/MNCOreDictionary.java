package Oneric.MNC.common;

import net.minecraftforge.oredict.OreDictionary;

/**
 * Cross-mod item recognition for The Ultimate Nether Mod.
 *
 * <p>1.7.10 has no item tags; the Forge Ore Dictionary is the only way other
 * mods can recognise an item as a generic ingot/gem/stick/ore/block. Without
 * these entries the mod's metals were invisible to ore-processing machines,
 * Tinkers' Construct, NEI filters, repair handlers and similar mods.
 */
public final class MNCOreDictionary
{
    private MNCOreDictionary()
    {
    }

    public static void register()
    {
        // Nether metals. "Nether Ingot" is the basic ingot, "Epic Nether Ingot"
        // is the one used by the Nether tools and armour.
        OreDictionary.registerOre("ingotNether", MNCItems.netheringot);
        OreDictionary.registerOre("ingotEpicNether", MNCItems.epicingot);

        // Plumbum is lead (Latin plumbum), so expose both names.
        OreDictionary.registerOre("ingotLead", MNCItems.ingotPlumbum);
        OreDictionary.registerOre("ingotPlumbum", MNCItems.ingotPlumbum);

        // Crafting components.
        OreDictionary.registerOre("gemFire", MNCItems.FireGem);
        OreDictionary.registerOre("stickWood", MNCItems.Netherstick);
        OreDictionary.registerOre("stickNether", MNCItems.Netherstick);

        // Ores and storage blocks.
        OreDictionary.registerOre("oreGold", MNCBlocks.NetherGold);
        OreDictionary.registerOre("oreLead", MNCBlocks.orePlumbum);
        OreDictionary.registerOre("orePlumbum", MNCBlocks.orePlumbum);
        OreDictionary.registerOre("blockNether", MNCBlocks.NetherBlock);
        OreDictionary.registerOre("blockEpicNether", MNCBlocks.NetherBlock);
    }
}
