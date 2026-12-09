package net.minecraft.src;

public class MathUtils {
   public static int getAverage(int[] vals) {
      if (vals.length <= 0) {
         return 0;
      } else {
         int var1 = 0;

         for (int var2 = 0; var2 < vals.length; var2++) {
            int var3 = vals[var2];
            var1 += var3;
         }

         return var1 / vals.length;
      }
   }
}
