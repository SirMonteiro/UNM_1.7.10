package Oneric.MNC.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;

public class MNCItemAxe extends ItemAxe
{
    public MNCItemAxe(Item.ToolMaterial material)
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
