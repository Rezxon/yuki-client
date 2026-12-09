package com.cheatbreaker.client.util;

import java.awt.image.BufferedImage;

public class ImageTransparencyUtil {
   public static boolean method_542(BufferedImage var0) {
      int var1 = var0.getWidth();
      int var2 = var0.getHeight();
      int[] var3 = var0.getRGB(0, 0, var1, var2, null, 0, var1);

      for (int var4 = var3.length - 1; var4 >= 0; var4--) {
         if ((var3[var4] & 0xFF000000) != -16777216) {
            return true;
         }
      }

      return false;
   }

   public static boolean method_543(BufferedImage var0, int var1) {
      int var2 = var0.getWidth();
      int var3 = var0.getHeight();
      int[] var4 = var0.getRGB(0, 0, var2, var3, null, 0, var2);

      for (int var5 = var4.length - 1; var5 >= 0; var5--) {
         int var6 = var4[var5] >> 24 & 0xFF;
         if (var6 < var1) {
            return true;
         }
      }

      return false;
   }

   public static void method_541(BufferedImage var0) {
      int var1 = var0.getWidth();
      int var2 = var0.getHeight();
      int[] var3 = var0.getRGB(0, 0, var1, var2, null, 0, var1);

      for (int var4 = var3.length - 1; var4 >= 0; var4--) {
         var3[var4] |= -16777216;
      }

      var0.setRGB(0, 0, var1, var2, var3, 0, var1);
   }
}
