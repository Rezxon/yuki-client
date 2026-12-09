package net.minecraft.enchantment;

import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;

public abstract class Enchantment {
   public static final Enchantment[] enchantmentsList = new Enchantment[256];
   public static final Enchantment[] enchantmentsBookList;
   public static final Enchantment protection = new EnchantmentProtection(0, 10, 0);
   public static final Enchantment fireProtection = new EnchantmentProtection(1, 5, 1);
   public static final Enchantment featherFalling = new EnchantmentProtection(2, 5, 2);
   public static final Enchantment blastProtection = new EnchantmentProtection(3, 2, 3);
   public static final Enchantment projectileProtection = new EnchantmentProtection(4, 5, 4);
   public static final Enchantment respiration = new EnchantmentOxygen(5, 2);
   public static final Enchantment aquaAffinity = new EnchantmentWaterWorker(6, 2);
   public static final Enchantment thorns = new EnchantmentThorns(7, 1);
   public static final Enchantment sharpness = new EnchantmentDamage(16, 10, 0);
   public static final Enchantment smite = new EnchantmentDamage(17, 5, 1);
   public static final Enchantment baneOfArthropods = new EnchantmentDamage(18, 5, 2);
   public static final Enchantment knockback = new EnchantmentKnockback(19, 5);
   public static final Enchantment fireAspect = new EnchantmentFireAspect(20, 2);
   public static final Enchantment looting = new EnchantmentLootBonus(21, 2, EnumEnchantmentType.weapon);
   public static final Enchantment efficiency = new EnchantmentDigging(32, 10);
   public static final Enchantment silkTouch = new EnchantmentUntouching(33, 1);
   public static final Enchantment unbreaking = new EnchantmentDurability(34, 5);
   public static final Enchantment fortune = new EnchantmentLootBonus(35, 2, EnumEnchantmentType.digger);
   public static final Enchantment power = new EnchantmentArrowDamage(48, 10);
   public static final Enchantment punch = new EnchantmentArrowKnockback(49, 2);
   public static final Enchantment flame = new EnchantmentArrowFire(50, 2);
   public static final Enchantment infinity = new EnchantmentArrowInfinite(51, 1);
   public static final Enchantment luckOfTheSea = new EnchantmentLootBonus(61, 2, EnumEnchantmentType.fishing_rod);
   public static final Enchantment lure = new EnchantmentFishingSpeed(62, 2, EnumEnchantmentType.fishing_rod);
   public final int effectId;
   private final int weight;
   public EnumEnchantmentType type;
   public String name;

   public Enchantment(int par1, int par2, EnumEnchantmentType par3) {
      this.effectId = par1;
      this.weight = par2;
      this.type = par3;
      if (enchantmentsList[par1] != null) {
         throw new IllegalArgumentException("Duplicate enchantment id!");
      } else {
         enchantmentsList[par1] = this;
      }
   }

   public int getWeight() {
      return this.weight;
   }

   public int getMinLevel() {
      return 1;
   }

   public int getMaxLevel() {
      return 1;
   }

   public int getMinEnchantability(int par1) {
      return 1 + par1 * 10;
   }

   public int getMaxEnchantability(int par1) {
      return this.getMinEnchantability(par1) + 5;
   }

   public int calcModifierDamage(int par1, DamageSource par2) {
      return 0;
   }

   public float func_152376_a(int par1, EnumCreatureAttribute par2) {
      return 0.0F;
   }

   public boolean canApplyTogether(Enchantment par1) {
      return this != par1;
   }

   public Enchantment setName(String par1) {
      this.name = par1;
      return this;
   }

   public String getName() {
      return "enchantment." + this.name;
   }

   public String getTranslatedName(int par1) {
      String var2 = StatCollector.translateToLocal(this.getName());
      return var2 + " " + StatCollector.translateToLocal("enchantment.level." + par1);
   }

   public boolean canApply(ItemStack par1) {
      return this.type.canEnchantItem(par1.getItem());
   }

   public void func_151368_a(EntityLivingBase var1, Entity var2, int var3) {
   }

   public void func_151367_b(EntityLivingBase var1, Entity var2, int var3) {
   }

   static {
      ArrayList var0 = new ArrayList();

      for (Enchantment var4 : enchantmentsList) {
         if (var4 != null) {
            var0.add(var4);
         }
      }

      enchantmentsBookList = (Enchantment[])var0.toArray(new Enchantment[0]);
   }
}
