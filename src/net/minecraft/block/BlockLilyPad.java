package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockLilyPad extends BlockBush {
   public BlockLilyPad() {
      float var1 = 1.025F * 0.4878049F;
      float var2 = 0.11830357F * 0.13207547F;
      this.setBlockBounds(
         0.82978725F * 0.6025641F - var1, 0.0F, 1.6363636F * 0.30555555F - var1, 0.39130434F * 1.2777778F + var1, var2, 0.3043478F * 1.6428572F + var1
      );
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public int getRenderType() {
      return 23;
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity collider) {
      if (collider == null || !(collider instanceof EntityBoat)) {
         super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return AxisAlignedBB.getBoundingBox(
         (double)x + this.minX, (double)y + this.maxZ, (double)z + this.minY, (double)x + this.minZ, (double)y + this.maxX, (double)z + this.maxY
      );
   }

   @Override
   public int getBlockColor() {
      return 2129968;
   }

   @Override
   public int getRenderColor(int meta) {
      return 2129968;
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      return 2129968;
   }

   @Override
   public boolean canPlaceBlockOn(Block ground) {
      return ground == Blocks.water;
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      return y >= 0 && y < 256 ? worldIn.a_(x, y - 1, z).getMaterial() == Material.water && worldIn.getBlockMetadata(x, y - 1, z) == 0 : false;
   }
}
