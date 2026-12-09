package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class BlockStainedGlassPane extends BlockPane {
   private static final IIcon[] field_150106_a = new IIcon[16];
   private static final IIcon[] field_150105_b = new IIcon[16];

   public BlockStainedGlassPane() {
      super("glass", "glass_pane_top", Material.glass, false);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public IIcon getItemIcon(int side, int meta) {
      return field_150106_a[meta % field_150106_a.length];
   }

   public IIcon func_150104_b(int par1) {
      return field_150105_b[~par1 & 15];
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return this.getItemIcon(side, ~meta & 15);
   }

   @Override
   public int damageDropped(int meta) {
      return meta;
   }

   public static int func_150103_c(int par1) {
      return par1 & 15;
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      for (int var4 = 0; var4 < field_150106_a.length; var4++) {
         list.add(new ItemStack(itemIn, 1, var4));
      }
   }

   @Override
   public int getRenderBlockPass() {
      return 1;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);

      for (int var2 = 0; var2 < field_150106_a.length; var2++) {
         field_150106_a[var2] = reg.registerIcon(this.getTextureName() + "_" + ItemDye.dyeIcons[func_150103_c(var2)]);
         field_150105_b[var2] = reg.registerIcon(this.getTextureName() + "_pane_top_" + ItemDye.dyeIcons[func_150103_c(var2)]);
      }
   }
}
