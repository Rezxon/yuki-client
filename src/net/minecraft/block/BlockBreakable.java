package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.Facing;
import net.minecraft.world.IBlockAccess;

public class BlockBreakable extends Block {
   private boolean ignoreSimilarity;
   private String name;

   public BlockBreakable(String par1, Material par2, boolean par3) {
      super(par2);
      this.ignoreSimilarity = par3;
      this.name = par1;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      Block var6 = worldIn.a_(x, y, z);
      if (this == Blocks.glass || this == Blocks.stained_glass) {
         if (worldIn.getBlockMetadata(x, y, z)
            != worldIn.getBlockMetadata(x - Facing.offsetsXForSide[side], y - Facing.offsetsYForSide[side], z - Facing.offsetsZForSide[side])) {
            return true;
         }

         if (var6 == this) {
            return false;
         }
      }

      return !this.ignoreSimilarity && var6 == this ? false : super.shouldSideBeRendered(worldIn, x, y, z, side);
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.name);
   }
}
