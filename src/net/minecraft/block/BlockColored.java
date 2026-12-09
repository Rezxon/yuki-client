package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class BlockColored extends Block {
   private IIcon[] field_150033_a;

   public BlockColored(Material par1) {
      super(par1);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return this.field_150033_a[meta % this.field_150033_a.length];
   }

   @Override
   public int damageDropped(int meta) {
      return meta;
   }

   public static int func_150032_b(int par1) {
      return func_150031_c(par1);
   }

   public static int func_150031_c(int par1) {
      return ~par1 & 15;
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      for (int var4 = 0; var4 < 16; var4++) {
         list.add(new ItemStack(itemIn, 1, var4));
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_150033_a = new IIcon[16];

      for (int var2 = 0; var2 < this.field_150033_a.length; var2++) {
         this.field_150033_a[var2] = reg.registerIcon(this.getTextureName() + "_" + ItemDye.dyeIcons[func_150031_c(var2)]);
      }
   }

   @Override
   public MapColor getMapColor(int meta) {
      return MapColor.getMapColorForBlockColored(meta);
   }
}
