package net.minecraft.enchantment;

import net.minecraft.util.WeightedRandom;

public class EnchantmentData extends WeightedRandom.Item {
   public final Enchantment enchantmentobj;
   public final int enchantmentLevel;

   public EnchantmentData(Enchantment par1, int par2) {
      super(par1.getWeight());
      this.enchantmentobj = par1;
      this.enchantmentLevel = par2;
   }

   public EnchantmentData(int par1, int par2) {
      this(Enchantment.enchantmentsList[par1], par2);
   }
}
