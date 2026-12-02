package Oneric.MNC.block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * ItemBlock for the mod's slabs.
 *
 * <p>Vanilla {@link net.minecraft.item.ItemSlab} is hard-wired to the vanilla
 * single/double slab blocks and cannot be used for custom slabs. This item adds
 * the two behaviours the original port lacked:
 * <ul>
 *   <li>placing a slab against the ceiling (upper half);</li>
 *   <li>combining two matching slabs into a double slab on the same block,
 *       instead of replacing them with the full source block.</li>
 * </ul>
 */
public class ItemBlockSlab extends ItemBlock
{
    public ItemBlockSlab(Block block)
    {
        super(block);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int meta)
    {
        return meta;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
    {
        Block clicked = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);

        if (clicked == this.field_150939_a && !BlockSlab.isDoubleSlab(meta) && stack.stackSize > 0)
        {
            boolean upper = BlockSlab.isUpperSlab(meta);
            boolean merge;

            if (side == 1)
            {
                merge = !upper;
            }
            else if (side == 0)
            {
                merge = upper;
            }
            else
            {
                merge = (!upper && hitY > 0.5D) || (upper && hitY < 0.5D);
            }

            if (merge)
            {
                if (!world.isRemote)
                {
                    world.setBlock(x, y, z, this.field_150939_a, meta | 1, 3);
                    world.playSoundEffect((double)x + 0.5D, (double)y + 0.5D, (double)z + 0.5D,
                            this.field_150939_a.stepSound.func_150496_b(),
                            (this.field_150939_a.stepSound.getVolume() + 1.0F) / 2.0F,
                            this.field_150939_a.stepSound.getPitch() * 0.8F);

                    if (!player.capabilities.isCreativeMode)
                    {
                        --stack.stackSize;
                    }
                }

                return true;
            }
        }

        return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
    }
}
