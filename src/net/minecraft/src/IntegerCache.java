package net.minecraft.src;

public class IntegerCache {
   private static final int CACHE_SIZE = 65535;
   private static final Integer[] cache = makeCache(65535);

   private static Integer[] makeCache(int size) {
      Integer[] var1 = new Integer[size];

      for (int var2 = 0; var2 < size; var2++) {
         var1[var2] = new Integer(var2);
      }

      return var1;
   }

   public static Integer valueOf(int value) {
      return value >= 0 && value < 65535 ? cache[value] : new Integer(value);
   }
}
