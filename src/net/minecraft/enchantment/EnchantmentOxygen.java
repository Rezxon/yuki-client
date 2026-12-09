package net.minecraft.enchantment;

public class EnchantmentOxygen extends Enchantment {
   public EnchantmentOxygen(int par1, int par2) {
      super(par1, par2, EnumEnchantmentType.armor_head);
      this.setName("oxygen");
   }

   @Override
   public int getMinEnchantability(int par1) {
      return 10 * par1;
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return this.getMinEnchantability(par1) + 30;
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }
}
