package net.minecraft.enchantment;

public class EnchantmentLootBonus extends Enchantment {
   public EnchantmentLootBonus(int par1, int par2, EnumEnchantmentType par3) {
      super(par1, par2, par3);
      if (par3 == EnumEnchantmentType.digger) {
         this.setName("lootBonusDigger");
      } else if (par3 == EnumEnchantmentType.fishing_rod) {
         this.setName("lootBonusFishing");
      } else {
         this.setName("lootBonus");
      }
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

   @Override
   public boolean canApplyTogether(Enchantment par1) {
      return super.canApplyTogether(par1) && par1.effectId != silkTouch.effectId;
   }
}
