package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

public class BlockHay extends BlockRotatedPillar {
   public BlockHay() {
      super(Material.grass);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public IIcon getSideIcon(int var1) {
      return this.blockIcon;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_150164_N = reg.registerIcon(this.getTextureName() + "_top");
      this.blockIcon = reg.registerIcon(this.getTextureName() + "_side");
   }
}
