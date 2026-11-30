package Oneric.MNC.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;

public class MNCItemPickaxe extends ItemPickaxe
{
    public MNCItemPickaxe(Item.ToolMaterial material)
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
