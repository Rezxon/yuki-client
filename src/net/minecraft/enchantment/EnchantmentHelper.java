package net.minecraft.enchantment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.WeightedRandom;

public class EnchantmentHelper {
   private static final Random enchantmentRand = new Random();
   private static final EnchantmentHelper.ModifierDamage enchantmentModifierDamage = new EnchantmentHelper.ModifierDamage(null);
   private static final EnchantmentHelper.ModifierLiving enchantmentModifierLiving = new EnchantmentHelper.ModifierLiving(null);
   private static final EnchantmentHelper.HurtIterator field_151388_d = new EnchantmentHelper.HurtIterator(null);
   private static final EnchantmentHelper.DamageIterator field_151389_e = new EnchantmentHelper.DamageIterator(null);

   public static int getEnchantmentLevel(int par1, ItemStack par2) {
      if (par2 == null) {
         return 0;
      } else {
         NBTTagList var2 = par2.getEnchantmentTagList();
         if (var2 == null) {
            return 0;
         } else {
            for (int var3 = 0; var3 < var2.tagCount(); var3++) {
               short var4 = var2.getCompoundTagAt(var3).getShort("id");
               short var5 = var2.getCompoundTagAt(var3).getShort("lvl");
               if (var4 == par1) {
                  return var5;
               }
            }

            return 0;
         }
      }
   }

   public static Map getEnchantments(ItemStack par1) {
      LinkedHashMap var1 = new LinkedHashMap();
      NBTTagList var2 = par1.getItem() == Items.enchanted_book ? Items.enchanted_book.func_92110_g(par1) : par1.getEnchantmentTagList();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.tagCount(); var3++) {
            short var4 = var2.getCompoundTagAt(var3).getShort("id");
            short var5 = var2.getCompoundTagAt(var3).getShort("lvl");
            var1.put(Integer.valueOf(var4), Integer.valueOf(var5));
         }
      }

      return var1;
   }

   public static void setEnchantments(Map par1, ItemStack par2) {
      NBTTagList var2 = new NBTTagList();

      for (int var4 : (Iterable<Integer>)(Iterable)par1.keySet()) {
         NBTTagCompound var5 = new NBTTagCompound();
         var5.setShort("id", (short)var4);
         var5.setShort("lvl", (short)((Integer)par1.get(var4)).intValue());
         var2.appendTag(var5);
         if (par2.getItem() == Items.enchanted_book) {
            Items.enchanted_book.addEnchantment(par2, new EnchantmentData(var4, (Integer)par1.get(var4)));
         }
      }

      if (var2.tagCount() > 0) {
         if (par2.getItem() != Items.enchanted_book) {
            par2.setTagInfo("ench", var2);
         }
      } else if (par2.hasTagCompound()) {
         par2.getTagCompound().removeTag("ench");
      }
   }

   public static int getMaxEnchantmentLevel(int par1, ItemStack[] par2) {
      if (par2 == null) {
         return 0;
      } else {
         int var2 = 0;

         for (ItemStack var6 : par2) {
            int var7 = getEnchantmentLevel(par1, var6);
            if (var7 > var2) {
               var2 = var7;
            }
         }

         return var2;
      }
   }

   private static void applyEnchantmentModifier(EnchantmentHelper.IModifier par1, ItemStack par2) {
      if (par2 != null) {
         NBTTagList var2 = par2.getEnchantmentTagList();
         if (var2 != null) {
            for (int var3 = 0; var3 < var2.tagCount(); var3++) {
               short var4 = var2.getCompoundTagAt(var3).getShort("id");
               short var5 = var2.getCompoundTagAt(var3).getShort("lvl");
               if (Enchantment.enchantmentsList[var4] != null) {
                  par1.calculateModifier(Enchantment.enchantmentsList[var4], var5);
               }
            }
         }
      }
   }

   private static void applyEnchantmentModifierArray(EnchantmentHelper.IModifier par1, ItemStack[] par2) {
      for (ItemStack var5 : par2) {
         applyEnchantmentModifier(par1, var5);
      }
   }

   public static int getEnchantmentModifierDamage(ItemStack[] par1, DamageSource par2) {
      enchantmentModifierDamage.damageModifier = 0;
      enchantmentModifierDamage.source = par2;
      applyEnchantmentModifierArray(enchantmentModifierDamage, par1);
      if (enchantmentModifierDamage.damageModifier > 25) {
         enchantmentModifierDamage.damageModifier = 25;
      }

      return (enchantmentModifierDamage.damageModifier + 1 >> 1) + enchantmentRand.nextInt((enchantmentModifierDamage.damageModifier >> 1) + 1);
   }

   public static float getEnchantmentModifierLiving(EntityLivingBase par1, EntityLivingBase par2) {
      return func_152377_a(par1.getHeldItem(), par2.getCreatureAttribute());
   }

   public static float func_152377_a(ItemStack par1, EnumCreatureAttribute par2) {
      enchantmentModifierLiving.livingModifier = 0.0F;
      enchantmentModifierLiving.entityLiving = par2;
      applyEnchantmentModifier(enchantmentModifierLiving, par1);
      return enchantmentModifierLiving.livingModifier;
   }

   public static void func_151384_a(EntityLivingBase par1, Entity par2) {
      field_151388_d.field_151363_b = par2;
      field_151388_d.field_151364_a = par1;
      applyEnchantmentModifierArray(field_151388_d, par1.getInventory());
      if (par2 instanceof EntityPlayer) {
         applyEnchantmentModifier(field_151388_d, par1.getHeldItem());
      }
   }

   public static void func_151385_b(EntityLivingBase par1, Entity par2) {
      field_151389_e.field_151366_a = par1;
      field_151389_e.field_151365_b = par2;
      applyEnchantmentModifierArray(field_151389_e, par1.getInventory());
      if (par1 instanceof EntityPlayer) {
         applyEnchantmentModifier(field_151389_e, par1.getHeldItem());
      }
   }

   public static int getKnockbackModifier(EntityLivingBase par1, EntityLivingBase par2) {
      return getEnchantmentLevel(Enchantment.knockback.effectId, par1.getHeldItem());
   }

   public static int getFireAspectModifier(EntityLivingBase par1) {
      return getEnchantmentLevel(Enchantment.fireAspect.effectId, par1.getHeldItem());
   }

   public static int getRespiration(EntityLivingBase par1) {
      return getMaxEnchantmentLevel(Enchantment.respiration.effectId, par1.getInventory());
   }

   public static int getEfficiencyModifier(EntityLivingBase par1) {
      return getEnchantmentLevel(Enchantment.efficiency.effectId, par1.getHeldItem());
   }

   public static boolean getSilkTouchModifier(EntityLivingBase par1) {
      return getEnchantmentLevel(Enchantment.silkTouch.effectId, par1.getHeldItem()) > 0;
   }

   public static int getFortuneModifier(EntityLivingBase par1) {
      return getEnchantmentLevel(Enchantment.fortune.effectId, par1.getHeldItem());
   }

   public static int func_151386_g(EntityLivingBase par1) {
      return getEnchantmentLevel(Enchantment.luckOfTheSea.effectId, par1.getHeldItem());
   }

   public static int func_151387_h(EntityLivingBase par1) {
      return getEnchantmentLevel(Enchantment.lure.effectId, par1.getHeldItem());
   }

   public static int getLootingModifier(EntityLivingBase par1) {
      return getEnchantmentLevel(Enchantment.looting.effectId, par1.getHeldItem());
   }

   public static boolean getAquaAffinityModifier(EntityLivingBase par1) {
      return getMaxEnchantmentLevel(Enchantment.aquaAffinity.effectId, par1.getInventory()) > 0;
   }

   public static ItemStack func_92099_a(Enchantment par1, EntityLivingBase par2) {
      for (ItemStack var5 : par2.getInventory()) {
         if (var5 != null && getEnchantmentLevel(par1.effectId, var5) > 0) {
            return var5;
         }
      }

      return null;
   }

   public static int calcItemStackEnchantability(Random par1, int par2, int par3, ItemStack par4) {
      Item var4 = par4.getItem();
      int var5 = var4.getItemEnchantability();
      if (var5 <= 0) {
         return 0;
      } else {
         if (par3 > 15) {
            par3 = 15;
         }

         int var6 = par1.nextInt(8) + 1 + (par3 >> 1) + par1.nextInt(par3 + 1);
         return par2 == 0 ? Math.max(var6 / 3, 1) : (par2 == 1 ? var6 * 2 / 3 + 1 : Math.max(var6, par3 * 2));
      }
   }

   public static ItemStack addRandomEnchantment(Random par1, ItemStack par2, int par3) {
      List var3 = buildEnchantmentList(par1, par2, par3);
      boolean var4 = par2.getItem() == Items.book;
      if (var4) {
         par2.setItem(Items.enchanted_book);
      }

      if (var3 != null) {
         for (EnchantmentData var6 : (Iterable<EnchantmentData>)(Iterable)var3) {
            if (var4) {
               Items.enchanted_book.addEnchantment(par2, var6);
            } else {
               par2.addEnchantment(var6.enchantmentobj, var6.enchantmentLevel);
            }
         }
      }

      return par2;
   }

   public static List buildEnchantmentList(Random par1, ItemStack par2, int par3) {
      Item var3 = par2.getItem();
      int var4 = var3.getItemEnchantability();
      if (var4 <= 0) {
         return null;
      } else {
         var4 /= 2;
         var4 = 1 + par1.nextInt((var4 >> 1) + 1) + par1.nextInt((var4 >> 1) + 1);
         int var5 = var4 + par3;
         float var6 = (par1.nextFloat() + par1.nextFloat() - 1.0F) * 0.06071429F * 2.4705882F;
         int var7 = (int)((float)var5 * (1.0F + var6) + 1.4418604F * 0.3467742F);
         if (var7 < 1) {
            var7 = 1;
         }

         ArrayList var8 = null;
         Map var9 = mapEnchantmentData(var7, par2);
         if (var9 != null && !var9.isEmpty()) {
            EnchantmentData var10 = (EnchantmentData)WeightedRandom.getRandomItem(par1, var9.values());
            if (var10 != null) {
               var8 = new ArrayList();
               var8.add(var10);

               for (int var11 = var7; par1.nextInt(50) <= var11; var11 >>= 1) {
                  Iterator var12 = var9.keySet().iterator();

                  while (var12.hasNext()) {
                     Integer var13 = (Integer)var12.next();
                     boolean var14 = true;

                     for (EnchantmentData var16 : (Iterable<EnchantmentData>)(Iterable)var8) {
                        if (!var16.enchantmentobj.canApplyTogether(Enchantment.enchantmentsList[var13])) {
                           var14 = false;
                           break;
                        }
                     }

                     if (!var14) {
                        var12.remove();
                     }
                  }

                  if (!var9.isEmpty()) {
                     EnchantmentData var19 = (EnchantmentData)WeightedRandom.getRandomItem(par1, var9.values());
                     var8.add(var19);
                  }
               }
            }
         }

         return var8;
      }
   }

   public static Map mapEnchantmentData(int par1, ItemStack par2) {
      Item var2 = par2.getItem();
      HashMap var3 = null;
      boolean var4 = par2.getItem() == Items.book;

      for (Enchantment var8 : Enchantment.enchantmentsList) {
         if (var8 != null && (var8.type.canEnchantItem(var2) || var4)) {
            for (int var9 = var8.getMinLevel(); var9 <= var8.getMaxLevel(); var9++) {
               if (par1 >= var8.getMinEnchantability(var9) && par1 <= var8.getMaxEnchantability(var9)) {
                  if (var3 == null) {
                     var3 = new HashMap();
                  }

                  var3.put(var8.effectId, new EnchantmentData(var8, var9));
               }
            }
         }
      }

      return var3;
   }

   public static final class DamageIterator implements EnchantmentHelper.IModifier {
      public EntityLivingBase field_151366_a;
      public Entity field_151365_b;

      private DamageIterator() {
      }

      @Override
      public void calculateModifier(Enchantment par1, int par2) {
         par1.func_151368_a(this.field_151366_a, this.field_151365_b, par2);
      }

      public DamageIterator(Object par1) {
         this();
      }
   }

   public static final class HurtIterator implements EnchantmentHelper.IModifier {
      public EntityLivingBase field_151364_a;
      public Entity field_151363_b;

      private HurtIterator() {
      }

      @Override
      public void calculateModifier(Enchantment par1, int par2) {
         par1.func_151367_b(this.field_151364_a, this.field_151363_b, par2);
      }

      public HurtIterator(Object par1) {
         this();
      }
   }

   public interface IModifier {
      void calculateModifier(Enchantment p_77493_1_, int p_77493_2_);
   }

   public static final class ModifierDamage implements EnchantmentHelper.IModifier {
      public int damageModifier;
      public DamageSource source;

      private ModifierDamage() {
      }

      @Override
      public void calculateModifier(Enchantment par1, int par2) {
         this.damageModifier = this.damageModifier + par1.calcModifierDamage(par2, this.source);
      }

      public ModifierDamage(Object par1) {
         this();
      }
   }

   public static final class ModifierLiving implements EnchantmentHelper.IModifier {
      public float livingModifier;
      public EnumCreatureAttribute entityLiving;

      private ModifierLiving() {
      }

      @Override
      public void calculateModifier(Enchantment par1, int par2) {
         this.livingModifier = this.livingModifier + par1.func_152376_a(par2, this.entityLiving);
      }

      public ModifierLiving(Object par1) {
         this();
      }
   }
}
