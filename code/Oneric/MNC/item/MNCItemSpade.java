package Oneric.MNC.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;

public class MNCItemSpade extends ItemSpade
{
    public MNCItemSpade(Item.ToolMaterial material)
    {
        super(material);
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack repairStack)
    {
        return MNCRepair.isRepairMaterial(this.toolMaterial, repairStack)
                || super.getIsRepairable(stack, repairStack);
    }
}
