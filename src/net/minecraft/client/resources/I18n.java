package net.minecraft.client.resources;

public class I18n {
   private static Locale i18nLocale;

   public static void setLocale(Locale par1) {
      i18nLocale = par1;
   }

   public static String format(String par1, Object... par2) {
      return i18nLocale.formatMessage(par1, par2);
   }
}
