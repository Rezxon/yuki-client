package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public class EnchantmentThorns extends Enchantment {
   public EnchantmentThorns(int par1, int par2) {
      super(par1, par2, EnumEnchantmentType.armor_torso);
      this.setName("thorns");
   }

   @Override
   public int getMinEnchantability(int par1) {
      return 10 + 20 * (par1 - 1);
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
      return par1.getItem() instanceof ItemArmor ? true : super.canApply(par1);
   }

   @Override
   public void func_151367_b(EntityLivingBase par1, Entity par2, int par3) {
      Random var4 = par1.getRNG();
      ItemStack var5 = EnchantmentHelper.func_92099_a(Enchantment.thorns, par1);
      if (func_92094_a(par3, var4)) {
         par2.attackEntityFrom(DamageSource.causeThornsDamage(par1), (float)func_92095_b(par3, var4));
         par2.playSound("damage.thorns", 1.28F * 0.390625F, 1.0F);
         if (var5 != null) {
            var5.damageItem(3, par1);
         }
      } else if (var5 != null) {
         var5.damageItem(1, par1);
      }
   }

   public static boolean func_92094_a(int par1, Random par2) {
      return par1 <= 0 ? false : par2.nextFloat() < 0.46551725F * 0.32222223F * (float)par1;
   }

   public static int func_92095_b(int par1, Random par2) {
      return par1 > 10 ? par1 - 10 : 1 + par2.nextInt(4);
   }
}
