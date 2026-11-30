package Oneric.MNC.item;

import Oneric.MNC.common.MNCItems;
import Oneric.MNC.common.mod_netherbr;
import Oneric.MNC.entity.EntityNetherArrow;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * Nether bow.
 *
 * <p>It extends {@link ItemBow} (instead of a plain item) so that 1.7.10's
 * enchantment table treats it as a bow: {@code EnumEnchantmentType.bow} checks
 * {@code instanceof ItemBow}, so Power/Punch/Flame/Infinity could never be
 * offered otherwise. The plain icon is reused for the "pulling" stages because
 * the mod ships a single {@code mnc_NBow.png} texture.
 */
public class ItemNetherBow extends ItemBow
{
    public int cooldown = 0;

    public ItemNetherBow()
    {
        super();
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setMaxDamage(3000);
    }

    public ItemNetherBow(int id)
    {
        this();
    }

    @Override
    public EnumRarity getRarity(ItemStack stack)
    {
        return EnumRarity.rare;
    }

    /**
     * 1 is the value vanilla bows use.
     */
    @Override
    public int getItemEnchantability()
    {
        return 1;
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack repairStack)
    {
        return repairStack != null && repairStack.getItem() == MNCItems.FireGem;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister registry)
    {
        this.itemIcon = registry.registerIcon(mod_netherbr.getId() + ":" + this.getUnlocalizedName().substring(5));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getItemIconForUseDuration(int duration)
    {
        return this.itemIcon;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack)
    {
        return 72000;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
    {
        if ((player.capabilities.isCreativeMode || player.inventory.hasItem(MNCItems.NArrow)) && this.cooldown == 0)
        {
            world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
            if (!world.isRemote)
            {
                world.spawnEntityInWorld(new EntityNetherArrow(world, player));
                stack.damageItem(1, player);
                this.cooldown = 16;
                if (!player.capabilities.isCreativeMode)
                {
                    player.inventory.consumeInventoryItem(MNCItems.NArrow);
                }
            }
        }
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected)
    {
        if (this.cooldown > 0)
        {
            this.cooldown--;
        }
        if (this.cooldown < 0)
        {
            this.cooldown = 0;
        }
    }
}
