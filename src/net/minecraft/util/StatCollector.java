package net.minecraft.util;

public class StatCollector {
   private static StringTranslate localizedName = StringTranslate.getInstance();
   private static StringTranslate fallbackTranslator = new StringTranslate();

   public static String translateToLocal(String par1) {
      return localizedName.translateKey(par1);
   }

   public static String translateToLocalFormatted(String par1, Object... par2) {
      return localizedName.translateKeyFormat(par1, par2);
   }

   public static String translateToFallback(String par1) {
      return fallbackTranslator.translateKey(par1);
   }

   public static boolean canTranslate(String par1) {
      return localizedName.isKeyTranslated(par1);
   }

   public static long getLastTranslationUpdateTimeInMilliseconds() {
      return localizedName.getLastUpdateTimeInMilliseconds();
   }
}
