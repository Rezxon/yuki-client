package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class BlockStainedGlass extends BlockBreakable {
   private static final IIcon[] field_149998_a = new IIcon[16];

   public BlockStainedGlass(Material par1) {
      super("glass", par1, false);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return field_149998_a[meta % field_149998_a.length];
   }

   @Override
   public int damageDropped(int meta) {
      return meta;
   }

   public static int func_149997_b(int par1) {
      return ~par1 & 15;
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      for (int var4 = 0; var4 < field_149998_a.length; var4++) {
         list.add(new ItemStack(itemIn, 1, var4));
      }
   }

   @Override
   public int getRenderBlockPass() {
      return 1;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      for (int var2 = 0; var2 < field_149998_a.length; var2++) {
         field_149998_a[var2] = reg.registerIcon(this.getTextureName() + "_" + ItemDye.dyeIcons[func_149997_b(var2)]);
      }
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public boolean canSilkHarvest() {
      return true;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }
}
