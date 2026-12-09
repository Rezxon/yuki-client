package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockReed extends Block {
   public BlockReed() {
      super(Material.plants);
      float var1 = 0.2554945F * 1.467742F;
      this.setBlockBounds(0.013513514F * 37.0F - var1, 0.0F, 3.0769231F * 0.1625F - var1, 0.0483871F * 10.333333F + var1, 1.0F, 4.266667F * 0.11718749F + var1);
      this.setTickRandomly(true);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if ((worldIn.a_(x, y - 1, z) == Blocks.reeds || this.func_150170_e(worldIn, x, y, z)) && worldIn.isAirBlock(x, y + 1, z)) {
         int var6 = 1;

         while (worldIn.a_(x, y - var6, z) == this) {
            var6++;
         }

         if (var6 < 3) {
            int var7 = worldIn.getBlockMetadata(x, y, z);
            if (var7 == 15) {
               worldIn.setBlock(x, y + 1, z, this);
               worldIn.setBlockMetadataWithNotify(x, y, z, 0, 4);
            } else {
               worldIn.setBlockMetadataWithNotify(x, y, z, var7 + 1, 4);
            }
         }
      }
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      Block var5 = worldIn.a_(x, y - 1, z);
      return var5 == this
         ? true
         : (
            var5 != Blocks.grass && var5 != Blocks.dirt && var5 != Blocks.sand
               ? false
               : (
                  worldIn.a_(x - 1, y - 1, z).getMaterial() == Material.water
                     ? true
                     : (
                        worldIn.a_(x + 1, y - 1, z).getMaterial() == Material.water
                           ? true
                           : (worldIn.a_(x, y - 1, z - 1).getMaterial() == Material.water ? true : worldIn.a_(x, y - 1, z + 1).getMaterial() == Material.water)
                     )
               )
         );
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      this.func_150170_e(worldIn, x, y, z);
   }

   public final boolean func_150170_e(World par1, int par2, int par3, int par4) {
      if (!this.canBlockStay(par1, par2, par3, par4)) {
         this.dropBlockAsItem(par1, par2, par3, par4, par1.getBlockMetadata(par2, par3, par4), 0);
         par1.setBlockToAir(par2, par3, par4);
         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      return this.canPlaceBlockAt(worldIn, x, y, z);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.reeds;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public int getRenderType() {
      return 1;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.reeds;
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      return worldIn.a_(x, z).getBiomeGrassColor(x, y, z);
   }
}
