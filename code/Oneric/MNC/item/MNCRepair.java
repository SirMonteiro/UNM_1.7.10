package Oneric.MNC.item;

import Oneric.MNC.common.MNCItems;
import Oneric.MNC.common.mod_netherbr;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

/**
 * Anvil-repair helper for the mod's custom tool/armour materials.
 *
 * <p>1.7.10 resolves the repair material through
 * {@code Item.ToolMaterial#func_150995_f()} / {@code ArmorMaterial#func_151685_b()}.
 * Those two methods only know the five vanilla materials and return {@code null}
 * for anything created with {@link net.minecraftforge.common.util.EnumHelper}.
 * Vanilla {@code ItemTool}/{@code ItemSword}/{@code ItemArmor} then fall back to
 * {@code Item#getIsRepairable}, which returns {@code false}. That is why the
 * custom ingots could not repair their own gear on an anvil.
 *
 * <p>Every tool, weapon and armour class of this mod therefore delegates to the
 * helpers below, mapping each custom material to the exact material used to
 * craft it.
 */
public final class MNCRepair
{
    private MNCRepair()
    {
    }

    public static boolean isRepairMaterial(Item.ToolMaterial material, ItemStack repairStack)
    {
        if (material == null || repairStack == null)
        {
            return false;
        }

        Item repairItem = repairStack.getItem();

        if (material == mod_netherbr.epicNetherT)
        {
            return repairItem == MNCItems.epicingot;
        }

        if (material == mod_netherbr.glowstoneT)
        {
            return repairItem == Item.getItemFromBlock(Blocks.glowstone);
        }

        if (material == mod_netherbr.diabloT)
        {
            return repairItem == MNCItems.FireGem;
        }

        if (material == mod_netherbr.gravityT)
        {
            return repairItem == MNCItems.epicingot;
        }

        return false;
    }

    public static boolean isRepairMaterial(ItemArmor.ArmorMaterial material, ItemStack repairStack)
    {
        if (material == null || repairStack == null)
        {
            return false;
        }

        Item repairItem = repairStack.getItem();

        if (material == mod_netherbr.epicNetherA)
        {
            return repairItem == MNCItems.epicingot;
        }

        if (material == mod_netherbr.glowstoneA)
        {
            return repairItem == Item.getItemFromBlock(Blocks.glowstone);
        }

        return false;
    }
}
