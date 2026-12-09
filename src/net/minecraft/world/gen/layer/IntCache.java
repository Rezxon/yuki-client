package net.minecraft.world.gen.layer;

import java.util.ArrayList;
import java.util.List;

public class IntCache {
   private static int intCacheSize = 256;
   private static List freeSmallArrays = new ArrayList();
   private static List inUseSmallArrays = new ArrayList();
   private static List freeLargeArrays = new ArrayList();
   private static List inUseLargeArrays = new ArrayList();

   public static synchronized int[] getIntCache(int par1) {
      if (par1 <= 256) {
         if (freeSmallArrays.isEmpty()) {
            int[] var5 = new int[256];
            inUseSmallArrays.add(var5);
            return var5;
         } else {
            int[] var4 = (int[])freeSmallArrays.remove(freeSmallArrays.size() - 1);
            inUseSmallArrays.add(var4);
            return var4;
         }
      } else if (par1 > intCacheSize) {
         intCacheSize = par1;
         freeLargeArrays.clear();
         inUseLargeArrays.clear();
         int[] var3 = new int[intCacheSize];
         inUseLargeArrays.add(var3);
         return var3;
      } else if (freeLargeArrays.isEmpty()) {
         int[] var2 = new int[intCacheSize];
         inUseLargeArrays.add(var2);
         return var2;
      } else {
         int[] var1 = (int[])freeLargeArrays.remove(freeLargeArrays.size() - 1);
         inUseLargeArrays.add(var1);
         return var1;
      }
   }

   public static synchronized void resetIntCache() {
      if (!freeLargeArrays.isEmpty()) {
         freeLargeArrays.remove(freeLargeArrays.size() - 1);
      }

      if (!freeSmallArrays.isEmpty()) {
         freeSmallArrays.remove(freeSmallArrays.size() - 1);
      }

      freeLargeArrays.addAll(inUseLargeArrays);
      freeSmallArrays.addAll(inUseSmallArrays);
      inUseLargeArrays.clear();
      inUseSmallArrays.clear();
   }

   public static synchronized String getCacheSizes() {
      return "cache: "
         + freeLargeArrays.size()
         + ", tcache: "
         + freeSmallArrays.size()
         + ", allocated: "
         + inUseLargeArrays.size()
         + ", tallocated: "
         + inUseSmallArrays.size();
   }
}
