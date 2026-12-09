package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class BlockBush extends Block {
   public BlockBush(Material par1) {
      super(par1);
      this.setTickRandomly(true);
      float var2 = 0.4117647F * 0.4857143F;
      this.setBlockBounds(
         0.037037037F * 13.5F - var2, 0.0F, 0.4047619F * 1.2352941F - var2, 0.6956522F * 0.71875F + var2, var2 * (float)3, 0.05882353F * 8.5F + var2
      );
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   public BlockBush() {
      this(Material.plants);
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return super.canPlaceBlockAt(worldIn, x, y, z) && this.canPlaceBlockOn(worldIn.a_(x, y - 1, z));
   }

   public boolean canPlaceBlockOn(Block ground) {
      return ground == Blocks.grass || ground == Blocks.dirt || ground == Blocks.farmland;
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      super.onNeighborBlockChange(worldIn, x, y, z, neighbor);
      this.checkAndDropBlock(worldIn, x, y, z);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      this.checkAndDropBlock(worldIn, x, y, z);
   }

   public void checkAndDropBlock(World worldIn, int x, int y, int z) {
      if (!this.canBlockStay(worldIn, x, y, z)) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlock(x, y, z, getBlockById(0), 0, 2);
      }
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      return this.canPlaceBlockOn(worldIn.a_(x, y - 1, z));
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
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
}
