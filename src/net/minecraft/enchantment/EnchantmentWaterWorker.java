package net.minecraft.enchantment;

public class EnchantmentWaterWorker extends Enchantment {
   public EnchantmentWaterWorker(int par1, int par2) {
      super(par1, par2, EnumEnchantmentType.armor_head);
      this.setName("waterWorker");
   }

   @Override
   public int getMinEnchantability(int par1) {
      return 1;
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return this.getMinEnchantability(par1) + 40;
   }

   @Override
   public int getMaxLevel() {
      return 1;
   }
}
