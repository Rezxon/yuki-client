package com.thevoxelbox.voxelmap.util;

import java.text.Collator;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

public class I18nUtils {
   public static String getString(String translateMe) {
      return I18n.format(translateMe);
   }

   public static Collator getLocaleAwareCollator() {
      String var0 = "en_US";

      try {
         var0 = Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode();
      } catch (NullPointerException var3) {
      }

      String[] var1 = var0.split("_");
      Locale var2 = new Locale(var1[0], var1.length > 1 ? var1[1] : "");
      return Collator.getInstance(var2);
   }
}
