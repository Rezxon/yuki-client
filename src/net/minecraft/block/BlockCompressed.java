package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

public class BlockCompressed extends Block {
   private final MapColor field_150202_a;

   public BlockCompressed(MapColor par1) {
      super(Material.iron);
      this.field_150202_a = par1;
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public MapColor getMapColor(int meta) {
      return this.field_150202_a;
   }
}
