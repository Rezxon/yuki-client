package net.minecraft.enchantment;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class EnchantmentDigging extends Enchantment {
   public EnchantmentDigging(int par1, int par2) {
      super(par1, par2, EnumEnchantmentType.digger);
      this.setName("digging");
   }

   @Override
   public int getMinEnchantability(int par1) {
      return 1 + 10 * (par1 - 1);
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return super.getMinEnchantability(par1) + 50;
   }

   @Override
   public int getMaxLevel() {
      return 5;
   }

   @Override
   public boolean canApply(ItemStack par1) {
      return par1.getItem() == Items.shears ? true : super.canApply(par1);
   }
}
