package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class EnchantmentDurability extends Enchantment {
   public EnchantmentDurability(int par1, int par2) {
      super(par1, par2, EnumEnchantmentType.breakable);
      this.setName("durability");
   }

   @Override
   public int getMinEnchantability(int par1) {
      return 5 + (par1 - 1) * 8;
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return super.getMinEnchantability(par1) + 50;
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }

   @Override
   public boolean canApply(ItemStack par1) {
      return par1.isItemStackDamageable() ? true : super.canApply(par1);
   }

   public static boolean negateDamage(ItemStack par1, int par2, Random par3) {
      return par1.getItem() instanceof ItemArmor && par3.nextFloat() < 0.53478265F * 1.1219512F ? false : par3.nextInt(par2 + 1) > 0;
   }
}
