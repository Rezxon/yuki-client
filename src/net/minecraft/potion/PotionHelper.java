package net.minecraft.potion;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

public class PotionHelper {
   public static final String field_77924_a = null;
   public static final String sugarEffect = "-0+1-2-3&4-4+13";
   public static final String ghastTearEffect = "+0-1-2-3&4-4+13";
   public static final String spiderEyeEffect = "-0-1+2-3&4-4+13";
   public static final String fermentedSpiderEyeEffect = "-0+3-4+13";
   public static final String speckledMelonEffect = "+0-1+2-3&4-4+13";
   public static final String blazePowderEffect = "+0-1-2+3&4-4+13";
   public static final String magmaCreamEffect = "+0+1-2-3&4-4+13";
   public static final String redstoneEffect = "-5+6-7";
   public static final String glowstoneEffect = "+5-6-7";
   public static final String gunpowderEffect = "+14&13-13";
   public static final String goldenCarrotEffect = "-0+1+2-3+13&4-4";
   public static final String field_151423_m = "+0-1+2+3+13&4-4";
   private static final HashMap potionRequirements = new HashMap();
   private static final HashMap potionAmplifiers = new HashMap();
   private static final HashMap field_77925_n = new HashMap();
   private static final String[] potionPrefixes = new String[]{
      "potion.prefix.mundane",
      "potion.prefix.uninteresting",
      "potion.prefix.bland",
      "potion.prefix.clear",
      "potion.prefix.milky",
      "potion.prefix.diffuse",
      "potion.prefix.artless",
      "potion.prefix.thin",
      "potion.prefix.awkward",
      "potion.prefix.flat",
      "potion.prefix.bulky",
      "potion.prefix.bungling",
      "potion.prefix.buttered",
      "potion.prefix.smooth",
      "potion.prefix.suave",
      "potion.prefix.debonair",
      "potion.prefix.thick",
      "potion.prefix.elegant",
      "potion.prefix.fancy",
      "potion.prefix.charming",
      "potion.prefix.dashing",
      "potion.prefix.refined",
      "potion.prefix.cordial",
      "potion.prefix.sparkling",
      "potion.prefix.potent",
      "potion.prefix.foul",
      "potion.prefix.odorless",
      "potion.prefix.rank",
      "potion.prefix.harsh",
      "potion.prefix.acrid",
      "potion.prefix.gross",
      "potion.prefix.stinky"
   };

   public static boolean checkFlag(int par1, int par2) {
      return (par1 & 1 << par2) != 0;
   }

   private static int isFlagSet(int var0, int var1) {
      return checkFlag(var0, var1) ? 1 : 0;
   }

   private static int isFlagUnset(int var0, int var1) {
      return checkFlag(var0, var1) ? 0 : 1;
   }

   public static int func_77909_a(int par1) {
      return func_77908_a(par1, 5, 4, 3, 2, 1);
   }

   public static int calcPotionLiquidColor(Collection par1) {
      int var1 = 3694022;
      if (par1 != null && !par1.isEmpty()) {
         float var2 = 0.0F;
         float var3 = 0.0F;
         float var4 = 0.0F;
         float var5 = 0.0F;

         for (PotionEffect var7 : (Iterable<PotionEffect>)(Iterable)par1) {
            int var8 = Potion.potionTypes[var7.getPotionID()].getLiquidColor();

            for (int var9 = 0; var9 <= var7.getAmplifier(); var9++) {
               var2 += (float)(var8 >> 16 & 0xFF) / (float)255;
               var3 += (float)(var8 >> 8 & 0xFF) / (float)255;
               var4 += (float)(var8 >> 0 & 0xFF) / (float)255;
               var5++;
            }
         }

         var2 = var2 / var5 * (float)255;
         var3 = var3 / var5 * (float)255;
         var4 = var4 / var5 * (float)255;
         return (int)var2 << 16 | (int)var3 << 8 | (int)var4;
      } else {
         return var1;
      }
   }

   public static boolean func_82817_b(Collection par1) {
      for (PotionEffect var2 : (Iterable<PotionEffect>)(Iterable)par1) {
         if (!var2.getIsAmbient()) {
            return false;
         }
      }

      return true;
   }

   public static int func_77915_a(int par1, boolean par2) {
      if (!par2) {
         if (field_77925_n.containsKey(par1)) {
            return (Integer)field_77925_n.get(par1);
         } else {
            int var2 = calcPotionLiquidColor(getPotionEffects(par1, false));
            field_77925_n.put(par1, var2);
            return var2;
         }
      } else {
         return calcPotionLiquidColor(getPotionEffects(par1, par2));
      }
   }

   public static String func_77905_c(int par1) {
      int var1 = func_77909_a(par1);
      return potionPrefixes[var1];
   }

   private static int func_77904_a(boolean par1, boolean par2, boolean par3, int par4, int par5, int par6, int par7) {
      int var7 = 0;
      if (par1) {
         var7 = isFlagUnset(par7, par5);
      } else if (par4 != -1) {
         if (par4 == 0 && countSetFlags(par7) == par5) {
            var7 = 1;
         } else if (par4 == 1 && countSetFlags(par7) > par5) {
            var7 = 1;
         } else if (par4 == 2 && countSetFlags(par7) < par5) {
            var7 = 1;
         }
      } else {
         var7 = isFlagSet(par7, par5);
      }

      if (par2) {
         var7 *= par6;
      }

      if (par3) {
         var7 *= -1;
      }

      return var7;
   }

   private static int countSetFlags(int par1) {
      int var1;
      for (var1 = 0; par1 > 0; var1++) {
         par1 &= par1 - 1;
      }

      return var1;
   }

   private static int parsePotionEffects(String par1, int par2, int par3, int par4) {
      if (par2 < par1.length() && par3 >= 0 && par2 < par3) {
         int var4 = par1.indexOf(124, par2);
         if (var4 >= 0 && var4 < par3) {
            int var18 = parsePotionEffects(par1, par2, var4 - 1, par4);
            if (var18 > 0) {
               return var18;
            } else {
               int var19 = parsePotionEffects(par1, var4 + 1, par3, par4);
               return var19 > 0 ? var19 : 0;
            }
         } else {
            int var5 = par1.indexOf(38, par2);
            if (var5 >= 0 && var5 < par3) {
               int var6 = parsePotionEffects(par1, par2, var5 - 1, par4);
               if (var6 <= 0) {
                  return 0;
               } else {
                  int var20 = parsePotionEffects(par1, var5 + 1, par3, par4);
                  return var20 <= 0 ? 0 : (var6 > var20 ? var6 : var20);
               }
            } else {
               boolean var7 = false;
               boolean var8 = false;
               boolean var9 = false;
               boolean var10 = false;
               boolean var11 = false;
               byte var12 = -1;
               int var13 = 0;
               int var14 = 0;
               int var15 = 0;

               for (int var16 = par2; var16 < par3; var16++) {
                  char var17 = par1.charAt(var16);
                  if (var17 >= '0' && var17 <= '9') {
                     if (var7) {
                        var14 = var17 - '0';
                        var8 = true;
                     } else {
                        var13 *= 10;
                        var13 += var17 - '0';
                        var9 = true;
                     }
                  } else if (var17 == '*') {
                     var7 = true;
                  } else if (var17 == '!') {
                     if (var9) {
                        var15 += func_77904_a(var10, var8, var11, var12, var13, var14, par4);
                        var10 = false;
                        var11 = false;
                        var7 = false;
                        var8 = false;
                        var9 = false;
                        var14 = 0;
                        var13 = 0;
                        var12 = -1;
                     }

                     var10 = true;
                  } else if (var17 == '-') {
                     if (var9) {
                        var15 += func_77904_a(var10, var8, var11, var12, var13, var14, par4);
                        var10 = false;
                        var11 = false;
                        var7 = false;
                        var8 = false;
                        var9 = false;
                        var14 = 0;
                        var13 = 0;
                        var12 = -1;
                     }

                     var11 = true;
                  } else if (var17 != '=' && var17 != '<' && var17 != '>') {
                     if (var17 == '+' && var9) {
                        var15 += func_77904_a(var10, var8, var11, var12, var13, var14, par4);
                        var10 = false;
                        var11 = false;
                        var7 = false;
                        var8 = false;
                        var9 = false;
                        var14 = 0;
                        var13 = 0;
                        var12 = -1;
                     }
                  } else {
                     if (var9) {
                        var15 += func_77904_a(var10, var8, var11, var12, var13, var14, par4);
                        var10 = false;
                        var11 = false;
                        var7 = false;
                        var8 = false;
                        var9 = false;
                        var14 = 0;
                        var13 = 0;
                        var12 = -1;
                     }

                     if (var17 == '=') {
                        var12 = 0;
                     } else if (var17 == '<') {
                        var12 = 2;
                     } else if (var17 == '>') {
                        var12 = 1;
                     }
                  }
               }

               if (var9) {
                  var15 += func_77904_a(var10, var8, var11, var12, var13, var14, par4);
               }

               return var15;
            }
         }
      } else {
         return 0;
      }
   }

   public static List getPotionEffects(int par1, boolean par2) {
      ArrayList var2 = null;

      for (Potion var6 : Potion.potionTypes) {
         if (var6 != null && (!var6.isUsable() || par2)) {
            String var7 = (String)potionRequirements.get(var6.getId());
            if (var7 != null) {
               int var8 = parsePotionEffects(var7, 0, var7.length(), par1);
               if (var8 > 0) {
                  int var9 = 0;
                  String var10 = (String)potionAmplifiers.get(var6.getId());
                  if (var10 != null) {
                     var9 = parsePotionEffects(var10, 0, var10.length(), par1);
                     if (var9 < 0) {
                        var9 = 0;
                     }
                  }

                  if (var6.isInstant()) {
                     var8 = 1;
                  } else {
                     var8 = 1200 * (var8 * 3 + (var8 - 1) * 2);
                     var8 >>= var9;
                     var8 = (int)Math.round((double)var8 * var6.getEffectiveness());
                     if ((par1 & 16384) != 0) {
                        var8 = (int)Math.round((double)var8 * 2.9605263529391834 * 0.25333333F + 1.1578947223124414 * 0.4318182F);
                     }
                  }

                  if (var2 == null) {
                     var2 = new ArrayList();
                  }

                  PotionEffect var11 = new PotionEffect(var6.getId(), var8, var9);
                  if ((par1 & 16384) != 0) {
                     var11.setSplashPotion(true);
                  }

                  var2.add(var11);
               }
            }
         }
      }

      return var2;
   }

   private static int brewBitOperations(int par1, int par2, boolean par3, boolean par4, boolean par5) {
      if (par5) {
         if (!checkFlag(par1, par2)) {
            return 0;
         }
      } else if (par3) {
         par1 &= ~(1 << par2);
      } else if (par4) {
         if ((par1 & 1 << par2) == 0) {
            par1 |= 1 << par2;
         } else {
            par1 &= ~(1 << par2);
         }
      } else {
         par1 |= 1 << par2;
      }

      return par1;
   }

   public static int applyIngredient(int par1, String par2) {
      byte var2 = 0;
      int var3 = par2.length();
      boolean var4 = false;
      boolean var5 = false;
      boolean var6 = false;
      boolean var7 = false;
      int var8 = 0;

      for (int var9 = var2; var9 < var3; var9++) {
         char var10 = par2.charAt(var9);
         if (var10 >= '0' && var10 <= '9') {
            var8 *= 10;
            var8 += var10 - '0';
            var4 = true;
         } else if (var10 == '!') {
            if (var4) {
               par1 = brewBitOperations(par1, var8, var6, var5, var7);
               var7 = false;
               var5 = false;
               var6 = false;
               var4 = false;
               var8 = 0;
            }

            var5 = true;
         } else if (var10 == '-') {
            if (var4) {
               par1 = brewBitOperations(par1, var8, var6, var5, var7);
               var7 = false;
               var5 = false;
               var6 = false;
               var4 = false;
               var8 = 0;
            }

            var6 = true;
         } else if (var10 == '+') {
            if (var4) {
               par1 = brewBitOperations(par1, var8, var6, var5, var7);
               var7 = false;
               var5 = false;
               var6 = false;
               var4 = false;
               var8 = 0;
            }
         } else if (var10 == '&') {
            if (var4) {
               par1 = brewBitOperations(par1, var8, var6, var5, var7);
               var7 = false;
               var5 = false;
               var6 = false;
               var4 = false;
               var8 = 0;
            }

            var7 = true;
         }
      }

      if (var4) {
         par1 = brewBitOperations(par1, var8, var6, var5, var7);
      }

      return par1 & 32767;
   }

   public static int func_77908_a(int par1, int par2, int par3, int par4, int par5, int par6) {
      return (checkFlag(par1, par2) ? 16 : 0)
         | (checkFlag(par1, par3) ? 8 : 0)
         | (checkFlag(par1, par4) ? 4 : 0)
         | (checkFlag(par1, par5) ? 2 : 0)
         | (checkFlag(par1, par6) ? 1 : 0);
   }

   static {
      potionRequirements.put(Potion.regeneration.getId(), "0 & !1 & !2 & !3 & 0+6");
      potionRequirements.put(Potion.moveSpeed.getId(), "!0 & 1 & !2 & !3 & 1+6");
      potionRequirements.put(Potion.fireResistance.getId(), "0 & 1 & !2 & !3 & 0+6");
      potionRequirements.put(Potion.heal.getId(), "0 & !1 & 2 & !3");
      potionRequirements.put(Potion.poison.getId(), "!0 & !1 & 2 & !3 & 2+6");
      potionRequirements.put(Potion.weakness.getId(), "!0 & !1 & !2 & 3 & 3+6");
      potionRequirements.put(Potion.harm.getId(), "!0 & !1 & 2 & 3");
      potionRequirements.put(Potion.moveSlowdown.getId(), "!0 & 1 & !2 & 3 & 3+6");
      potionRequirements.put(Potion.damageBoost.getId(), "0 & !1 & !2 & 3 & 3+6");
      potionRequirements.put(Potion.nightVision.getId(), "!0 & 1 & 2 & !3 & 2+6");
      potionRequirements.put(Potion.invisibility.getId(), "!0 & 1 & 2 & 3 & 2+6");
      potionRequirements.put(Potion.waterBreathing.getId(), "0 & !1 & 2 & 3 & 2+6");
      potionAmplifiers.put(Potion.moveSpeed.getId(), "5");
      potionAmplifiers.put(Potion.digSpeed.getId(), "5");
      potionAmplifiers.put(Potion.damageBoost.getId(), "5");
      potionAmplifiers.put(Potion.regeneration.getId(), "5");
      potionAmplifiers.put(Potion.harm.getId(), "5");
      potionAmplifiers.put(Potion.heal.getId(), "5");
      potionAmplifiers.put(Potion.resistance.getId(), "5");
      potionAmplifiers.put(Potion.poison.getId(), "5");
   }
}
