package net.minecraft.util;

import java.util.Collection;
import java.util.Random;

public class WeightedRandom {
   public static int getTotalWeight(Collection par1) {
      int var1 = 0;

      for (WeightedRandom.Item var2 : (Iterable<WeightedRandom.Item>)(Iterable)par1) {
         var1 += var2.itemWeight;
      }

      return var1;
   }

   public static WeightedRandom.Item getRandomItem(Random par1, Collection par2, int par3) {
      if (par3 <= 0) {
         throw new IllegalArgumentException();
      } else {
         int var3 = par1.nextInt(par3);

         for (WeightedRandom.Item var5 : (Iterable<WeightedRandom.Item>)(Iterable)par2) {
            var3 -= var5.itemWeight;
            if (var3 < 0) {
               return var5;
            }
         }

         return null;
      }
   }

   public static WeightedRandom.Item getRandomItem(Random par1, Collection par2) {
      return getRandomItem(par1, par2, getTotalWeight(par2));
   }

   public static int getTotalWeight(WeightedRandom.Item[] par1) {
      int var1 = 0;

      for (WeightedRandom.Item var5 : par1) {
         var1 += var5.itemWeight;
      }

      return var1;
   }

   public static WeightedRandom.Item getRandomItem(Random par1, WeightedRandom.Item[] par2, int par3) {
      if (par3 <= 0) {
         throw new IllegalArgumentException();
      } else {
         int var3 = par1.nextInt(par3);

         for (WeightedRandom.Item var7 : par2) {
            var3 -= var7.itemWeight;
            if (var3 < 0) {
               return var7;
            }
         }

         return null;
      }
   }

   public static WeightedRandom.Item getRandomItem(Random par1, WeightedRandom.Item[] par2) {
      return getRandomItem(par1, par2, getTotalWeight(par2));
   }

   public static class Item {
      public int itemWeight;

      public Item(int par1) {
         this.itemWeight = par1;
      }
   }
}
