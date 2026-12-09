package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockLadder extends Block {
   public BlockLadder() {
      super(Material.circuits);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getCollisionBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getSelectedBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      this.func_149797_b(worldIn.getBlockMetadata(x, y, z));
   }

   public void func_149797_b(int par1) {
      float var2 = 0.90625F * 0.13793103F;
      if (par1 == 2) {
         this.setBlockBounds(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
      }

      if (par1 == 3) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
      }

      if (par1 == 4) {
         this.setBlockBounds(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }

      if (par1 == 5) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
      }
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
      return 8;
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return worldIn.a_(x - 1, y, z).isNormalCube()
         ? true
         : (worldIn.a_(x + 1, y, z).isNormalCube() ? true : (worldIn.a_(x, y, z - 1).isNormalCube() ? true : worldIn.a_(x, y, z + 1).isNormalCube()));
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      int var10 = meta;
      if ((meta == 0 || side == 2) && worldIn.a_(x, y, z + 1).isNormalCube()) {
         var10 = 2;
      }

      if ((var10 == 0 || side == 3) && worldIn.a_(x, y, z - 1).isNormalCube()) {
         var10 = 3;
      }

      if ((var10 == 0 || side == 4) && worldIn.a_(x + 1, y, z).isNormalCube()) {
         var10 = 4;
      }

      if ((var10 == 0 || side == 5) && worldIn.a_(x - 1, y, z).isNormalCube()) {
         var10 = 5;
      }

      return var10;
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      boolean var7 = false;
      if (var6 == 2 && worldIn.a_(x, y, z + 1).isNormalCube()) {
         var7 = true;
      }

      if (var6 == 3 && worldIn.a_(x, y, z - 1).isNormalCube()) {
         var7 = true;
      }

      if (var6 == 4 && worldIn.a_(x + 1, y, z).isNormalCube()) {
         var7 = true;
      }

      if (var6 == 5 && worldIn.a_(x - 1, y, z).isNormalCube()) {
         var7 = true;
      }

      if (!var7) {
         this.dropBlockAsItem(worldIn, x, y, z, var6, 0);
         worldIn.setBlockToAir(x, y, z);
      }

      super.onNeighborBlockChange(worldIn, x, y, z, neighbor);
   }

   @Override
   public int quantityDropped(Random random) {
      return 1;
   }
}
