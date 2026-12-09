package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

public class BlockGlass extends BlockBreakable {
   public BlockGlass(Material par1, boolean par2) {
      super("glass", par1, par2);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public int getRenderBlockPass() {
      return 0;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public boolean canSilkHarvest() {
      return true;
   }
}
