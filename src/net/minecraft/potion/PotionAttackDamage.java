package net.minecraft.potion;

import net.minecraft.entity.ai.attributes.AttributeModifier;

public class PotionAttackDamage extends Potion {
   public PotionAttackDamage(int par1, boolean par2, int par3) {
      super(par1, par2, par3);
   }

   @Override
   public double func_111183_a(int par1, AttributeModifier par2) {
      return this.id == Potion.weakness.id ? (double)(0.5441176F * -0.91891897F * (float)(par1 + 1)) : 2.0 * 0.65 * (double)(par1 + 1);
   }
}
