package Oneric.MNC.block;

import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import Oneric.MNC.common.mod_netherbr;
import Oneric.MNC.dimensions.BiomeGenCrazy;
import Oneric.MNC.world.gen.WorldGenDeadTree;
import Oneric.MNC.world.gen.WorldGenFireTree;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.EnumPlantType;

public class BlockFireSapling extends BlockBush implements IGrowable
{
    public BlockFireSapling()
    {
        super(Material.plants);
        float var3 = 0.4F;
        this.setBlockBounds(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var3 * 2.0F, 0.5F + var3);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setStepSound(Block.soundTypeGrass);
    }

    public BlockFireSapling(int par1)
    {
        this();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister registry)
    {
        this.blockIcon = registry.registerIcon(mod_netherbr.getId() + ":" + (this.getUnlocalizedName().substring(5)));
    }

    @Override
    public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z)
    {
        return EnumPlantType.Nether;
    }

    @Override
    protected boolean canPlaceBlockOn(Block block)
    {
        return block == Blocks.netherrack || block == Blocks.soul_sand;
    }

    @Override
    public boolean canPlaceBlockAt(World wld, int x, int y, int z)
    {
        Block b = wld.getBlock(x, y - 1, z);
        return b == Blocks.netherrack || b == Blocks.soul_sand;
    }

    @Override
    public boolean canBlockStay(World wld, int x, int y, int z)
    {
        Block b = wld.getBlock(x, y - 1, z);
        return b == Blocks.netherrack || b == Blocks.soul_sand;
    }

    @Override
    public void updateTick(World par1World, int par2, int par3, int par4, Random par5Random)
    {
        if (!par1World.isRemote)
        {
            super.updateTick(par1World, par2, par3, par4, par5Random);

            if (par1World.getBlockLightValue(par2, par3 + 1, par4) >= 3 && par5Random.nextInt(7) == 0)
            {
                int var6 = par1World.getBlockMetadata(par2, par3, par4);

                if ((var6 & 8) == 0)
                {
                    par1World.setBlockMetadataWithNotify(par2, par3, par4, var6 | 8, 2);
                }
                else
                {
                    this.growTree(par1World, par2, par3, par4, par5Random, false);
                }
            }
        }
    }

    /**
     * Bone meal: the only way to grow a Netherwood sapling in the overworld.
     */
    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isClient)
    {
        return true;
    }

    @Override
    public boolean func_149852_a(World world, Random rand, int x, int y, int z)
    {
        return rand.nextFloat() < 0.45F;
    }

    @Override
    public void func_149853_b(World world, Random rand, int x, int y, int z)
    {
        this.growTree(world, x, y, z, rand, true);
    }

    public void growTree(World par1World, int par2, int par3, int par4, Random par5Random)
    {
        this.growTree(par1World, par2, par3, par4, par5Random, false);
    }

    public void growTree(World par1World, int par2, int par3, int par4, Random par5Random, boolean fromBonemeal)
    {
        BiomeGenBase biome = par1World.getBiomeGenForCoords(par2, par4);
        boolean netherBiome = biome == BiomeGenBase.hell || biome instanceof BiomeGenCrazy;

        // Natural growth stays Nether/Fallen Sky only. Bone meal works anywhere,
        // including the overworld.
        if (!fromBonemeal && !netherBiome)
        {
            return;
        }

        int var6 = par1World.getBlockMetadata(par2, par3, par4) & 3;
        WorldGenerator var7 = new WorldGenFireTree(true);

        if (biome instanceof BiomeGenCrazy)
        {
            if (par1World.rand.nextInt(75) != 0)
            {
                var7 = new WorldGenDeadTree(true);
            }
        }

        par1World.setBlock(par2, par3, par4, Blocks.air, 0, 2);

        if (!var7.generate(par1World, par5Random, par2, par3, par4))
        {
            par1World.setBlock(par2, par3, par4, this, var6, 2);
        }
    }
}
