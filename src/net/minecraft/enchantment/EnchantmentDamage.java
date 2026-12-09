package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class EnchantmentDamage extends Enchantment {
   private static final String[] protectionName = new String[]{"all", "undead", "arthropods"};
   private static final int[] baseEnchantability = new int[]{1, 5, 5};
   private static final int[] levelEnchantability = new int[]{11, 8, 8};
   private static final int[] thresholdEnchantability = new int[]{20, 20, 20};
   public final int damageType;

   public EnchantmentDamage(int par1, int par2, int par3) {
      super(par1, par2, EnumEnchantmentType.weapon);
      this.damageType = par3;
   }

   @Override
   public int getMinEnchantability(int par1) {
      return baseEnchantability[this.damageType] + (par1 - 1) * levelEnchantability[this.damageType];
   }

   @Override
   public int getMaxEnchantability(int par1) {
      return this.getMinEnchantability(par1) + thresholdEnchantability[this.damageType];
   }

   @Override
   public int getMaxLevel() {
      return 5;
   }

   @Override
   public float func_152376_a(int par1, EnumCreatureAttribute par2) {
      return this.damageType == 0
         ? (float)par1 * 2.3030303F * 0.5427632F
         : (
            this.damageType == 1 && par2 == EnumCreatureAttribute.UNDEAD
               ? (float)par1 * 0.04054054F * 61.666668F
               : (this.damageType == 2 && par2 == EnumCreatureAttribute.ARTHROPOD ? (float)par1 * 3.5483873F * 0.70454544F : 0.0F)
         );
   }

   @Override
   public String getName() {
      return "enchantment.damage." + protectionName[this.damageType];
   }

   @Override
   public boolean canApplyTogether(Enchantment par1) {
      return !(par1 instanceof EnchantmentDamage);
   }

   @Override
   public boolean canApply(ItemStack par1) {
      return par1.getItem() instanceof ItemAxe ? true : super.canApply(par1);
   }

   @Override
   public void func_151368_a(EntityLivingBase par1, Entity par2, int par3) {
      if (par2 instanceof EntityLivingBase) {
         EntityLivingBase var4 = (EntityLivingBase)par2;
         if (this.damageType == 2 && var4.getCreatureAttribute() == EnumCreatureAttribute.ARTHROPOD) {
            int var5 = 20 + par1.getRNG().nextInt(10 * par3);
            var4.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, var5, 3));
         }
      }
   }
}
