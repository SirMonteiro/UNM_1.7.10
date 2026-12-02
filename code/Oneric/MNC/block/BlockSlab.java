package Oneric.MNC.block;

import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import Oneric.MNC.common.MNCBlocks;
import Oneric.MNC.common.MNCItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Custom slab block used by the glowstone, obsidian and netherwood slabs.
 *
 * <p>Metadata layout:
 * <ul>
 *   <li>bit 0x1 - double slab (a full block made of two slabs)</li>
 *   <li>bit 0x8 - upper half (placed against the bottom of a block)</li>
 * </ul>
 *
 * <p>The original port used a single always-lower block and converted a second
 * slab into the full source block. That made it impossible to place slabs on
 * the ceiling and turned two slabs into a vanilla block that could not be split
 * again. This implementation keeps both halves as proper slab metadata so the
 * anvil-free vanilla rules (and every other mod) can work with them.
 */
public class BlockSlab extends Block {

	private boolean diamondrequires;

	public BlockSlab(boolean j) {
		super(Material.rock);
		this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
		this.setCreativeTab(CreativeTabs.tabBlock);
		this.setHardness(1.0F);
		this.diamondrequires = j;
	}

	public BlockSlab(int par1, boolean j) {
		this(j);
	}

	public static boolean isDoubleSlab(int meta)
	{
		return (meta & 1) != 0;
	}

	public static boolean isUpperSlab(int meta)
	{
		return (meta & 8) != 0;
	}

	private void setSlabBounds(int meta)
	{
		if (isDoubleSlab(meta))
		{
			this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
		}
		else if (isUpperSlab(meta))
		{
			this.setBlockBounds(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
		}
		else
		{
			this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
		}
	}

	@Override
	public boolean renderAsNormalBlock()
	{
		return false;
	}

	@Override
	public boolean isOpaqueCube()
	{
		return false;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z)
	{
		this.setSlabBounds(world.getBlockMetadata(x, y, z));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void setBlockBoundsForItemRender()
	{
		this.setSlabBounds(0);
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, java.util.List list, Entity entity)
	{
		this.setSlabBounds(world.getBlockMetadata(x, y, z));
		super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z)
	{
		this.setSlabBounds(world.getBlockMetadata(x, y, z));
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		boolean upper;

		if (side == 0)
		{
			upper = true;
		}
		else if (side == 1)
		{
			upper = false;
		}
		else
		{
			upper = hitY > 0.5D;
		}

		meta &= ~8;
		return upper ? meta | 8 : meta;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune)
	{
		return Item.getItemFromBlock(this);
	}

	@Override
	public int damageDropped(int meta)
	{
		// Strip the double flag but keep the upper/lower half flag.
		return meta & ~1;
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z)
	{
		return world.getBlockMetadata(x, y, z) & ~1;
	}

	/**
	 * A double slab is two slabs in one block: breaking it must return two
	 * single slabs, exactly like vanilla stone slabs.
	 */
	@Override
	public void dropBlockAsItemWithChance(World world, int x, int y, int z, int meta, float chance, int fortune)
	{
		if (world.isRemote || world.restoringBlockSnapshots)
		{
			return;
		}

		Item item = this.getItemDropped(meta, world.rand, fortune);

		if (item == null)
		{
			return;
		}

		int count = isDoubleSlab(meta) ? 2 : 1;

		for (int i = 0; i < count; ++i)
		{
			this.dropBlockAsItem(world, x, y, z, new ItemStack(item, 1, this.damageDropped(meta)));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int par1, int par2)
	{
		IIcon tmp = Blocks.glowstone.getIcon(par1, par2);

		if (this == MNCBlocks.OSlab)
		{
			tmp = Blocks.obsidian.getIcon(par1, par2);
		}

		if (this == MNCBlocks.NWSlab && MNCBlocks.Netherplanks != null)
		{
			tmp = MNCBlocks.Netherplanks.getIcon(par1, par2);
		}

		return tmp;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side)
	{
		return this.getIcon(side, world.getBlockMetadata(x, y, z));
	}

	@Override
	public void harvestBlock(World world, EntityPlayer entityplayer, int i, int j, int k, int l)
	{
		if (diamondrequires)
		{
			if (entityplayer.getCurrentEquippedItem() != null &&
			   (entityplayer.getCurrentEquippedItem().getItem() == Items.diamond_pickaxe ||
			    entityplayer.getCurrentEquippedItem().getItem() == MNCItems.NetherPickaxe))
			{
				super.harvestBlock(world, entityplayer, i, j, k, l);
			}
		}
		else
		{
			super.harvestBlock(world, entityplayer, i, j, k, l);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconregister)
	{
	}
}
