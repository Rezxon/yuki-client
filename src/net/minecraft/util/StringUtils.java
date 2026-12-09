package net.minecraft.util;

import java.util.regex.Pattern;

public class StringUtils {
   private static final Pattern patternControlCode = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");

   public static String ticksToElapsedTime(int par1) {
      int var1 = par1 / 20;
      int var2 = var1 / 60;
      var1 %= 60;
      return var1 < 10 ? var2 + ":0" + var1 : var2 + ":" + var1;
   }

   public static String stripControlCodes(String par1) {
      return patternControlCode.matcher(par1).replaceAll("");
   }

   public static boolean isNullOrEmpty(String par1) {
      return par1 == null || "".equals(par1);
   }
}
