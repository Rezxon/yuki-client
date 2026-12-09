package net.minecraft.enchantment;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class EnchantmentUntouching extends Enchantment {
   public EnchantmentUntouching(int par1, int par2) {
      super(par1, par2, EnumEnchantmentType.digger);
      this.setName("untouching");
   }

   @Override
   public int getMinEnchantability(int par1) {
      return 15;
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return super.getMinEnchantability(par1) + 50;
   }

   @Override
   public int getMaxLevel() {
      return 1;
   }

   @Override
   public boolean canApplyTogether(Enchantment par1) {
      return super.canApplyTogether(par1) && par1.effectId != fortune.effectId;
   }

   @Override
   public boolean canApply(ItemStack par1) {
      return par1.getItem() == Items.shears ? true : super.canApply(par1);
   }
}
