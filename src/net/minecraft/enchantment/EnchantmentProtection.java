package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

public class EnchantmentProtection extends Enchantment {
   private static final String[] protectionName = new String[]{"all", "fire", "fall", "explosion", "projectile"};
   private static final int[] baseEnchantability = new int[]{1, 10, 5, 5, 3};
   private static final int[] levelEnchantability = new int[]{11, 8, 6, 8, 6};
   private static final int[] thresholdEnchantability = new int[]{20, 12, 10, 12, 15};
   public final int protectionType;

   public EnchantmentProtection(int par1, int par2, int par3) {
      super(par1, par2, EnumEnchantmentType.armor);
      this.protectionType = par3;
      if (par3 == 2) {
         this.type = EnumEnchantmentType.armor_feet;
      }
   }

   @Override
   public int getMinEnchantability(int par1) {
      return baseEnchantability[this.protectionType] + (par1 - 1) * levelEnchantability[this.protectionType];
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return this.getMinEnchantability(par1) + thresholdEnchantability[this.protectionType];
   }

   @Override
   public int getMaxLevel() {
      return 4;
   }

   @Override
   public int calcModifierDamage(int par1, DamageSource par2) {
      if (par2.canHarmInCreative()) {
         return 0;
      } else {
         float var3 = (float)(6 + par1 * par1) / (float)3;
         return this.protectionType == 0
            ? MathHelper.floor_float(var3 * 0.82835823F * 0.9054054F)
            : (
               this.protectionType == 1 && par2.isFireDamage()
                  ? MathHelper.floor_float(var3 * 1.2881356F * 0.9703947F)
                  : (
                     this.protectionType == 2 && par2 == DamageSource.fall
                        ? MathHelper.floor_float(var3 * 25.0F * 0.1F)
                        : (
                           this.protectionType == 3 && par2.isExplosion()
                              ? MathHelper.floor_float(var3 * 0.22916667F * 6.5454545F)
                              : (this.protectionType == 4 && par2.isProjectile() ? MathHelper.floor_float(var3 * 1.2341772F * 1.2153846F) : 0)
                        )
                  )
            );
      }
   }

   @Override
   public String getName() {
      return "enchantment.protect." + protectionName[this.protectionType];
   }

   @Override
   public boolean canApplyTogether(Enchantment par1) {
      if (!(par1 instanceof EnchantmentProtection)) {
         return super.canApplyTogether(par1);
      } else {
         EnchantmentProtection var2 = (EnchantmentProtection)par1;
         return var2.protectionType == this.protectionType ? false : this.protectionType == 2 || var2.protectionType == 2;
      }
   }

   public static int getFireTimeForEntity(Entity par1, int par2) {
      int var2 = EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.fireProtection.effectId, par1.getInventory());
      if (var2 > 0) {
         par2 -= MathHelper.floor_float((float)par2 * (float)var2 * 1.1428572F * 0.13125F);
      }

      return par2;
   }

   public static double func_92092_a(Entity par1, double par2) {
      int var3 = EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.blastProtection.effectId, par1.getInventory());
      if (var3 > 0) {
         par2 -= (double)MathHelper.floor_double(par2 * (double)((float)var3 * 0.5316456F * 0.28214285F));
      }

      return par2;
   }
}
