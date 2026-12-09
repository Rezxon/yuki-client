package net.minecraft.block;

import com.cheatbreaker.client.custom.PerfTweaks;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

public class BlockLeavesBase extends Block {
   public boolean field_150121_P;

   public BlockLeavesBase(Material par1, boolean par2) {
      super(par1);
      this.field_150121_P = par2;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      Block var6 = worldIn.a_(x, y, z);
      if (PerfTweaks.isLeavesCulling() && var6 instanceof BlockLeaves) {
         return false;
      }

      return !this.field_150121_P && var6 == this ? false : super.shouldSideBeRendered(worldIn, x, y, z, side);
   }
}
