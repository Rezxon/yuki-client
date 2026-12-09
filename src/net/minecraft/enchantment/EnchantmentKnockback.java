package net.minecraft.enchantment;

public class EnchantmentKnockback extends Enchantment {
   public EnchantmentKnockback(int par1, int par2) {
      super(par1, par2, EnumEnchantmentType.weapon);
      this.setName("knockback");
   }

   @Override
   public int getMinEnchantability(int par1) {
      return 5 + 20 * (par1 - 1);
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return super.getMinEnchantability(par1) + 50;
   }

   @Override
   public int getMaxLevel() {
      return 2;
   }
}
