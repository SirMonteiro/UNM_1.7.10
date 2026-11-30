package Oneric.MNC.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;

public class MNCItemHoe extends ItemHoe
{
    public MNCItemHoe(Item.ToolMaterial material)
    {
        super(material);
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack repairStack)
    {
        return MNCRepair.isRepairMaterial(this.theToolMaterial, repairStack)
                || super.getIsRepairable(stack, repairStack);
    }

    /**
     * Vanilla 1.7.10 {@code ItemHoe} never overrides {@code getItemEnchantability},
     * so custom hoes would always report 0 and could never be enchanted. Mirror
     * the behaviour of the other tools and use the material's enchantability.
     */
    @Override
    public int getItemEnchantability()
    {
        return this.theToolMaterial.getEnchantability();
    }
}
