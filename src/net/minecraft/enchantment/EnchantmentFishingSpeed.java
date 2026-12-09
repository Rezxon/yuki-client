package net.minecraft.enchantment;

public class EnchantmentFishingSpeed extends Enchantment {
   public EnchantmentFishingSpeed(int par1, int par2, EnumEnchantmentType par3) {
      super(par1, par2, par3);
      this.setName("fishingSpeed");
   }

   @Override
   public int getMinEnchantability(int par1) {
      return 15 + (par1 - 1) * 9;
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return super.getMinEnchantability(par1) + 50;
   }

   @Override
   public int getMaxLevel() {
      return 3;
   }
}
