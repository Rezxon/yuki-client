package com.cheatbreaker.client.custom;

import java.io.File;
import net.minecraft.client.gui.FontRenderer;

public class FPRow {
   private static final String S = "§";

   public static void text(FontRenderer var0, boolean var1, File var2, int var3, int var4, int var5, int var6) {
      int var7 = var5 + 35;
      if (var1) {
         String var8 = var4 > 0 && var2 != null ? var2.getName() : "Home";
         var0.drawStringWithShadow("§a.. §fBack", (float)var7, (float)(var6 + 1), 16777215);
         var0.drawStringWithShadow("to " + var8, (float)var7, (float)(var6 + 12), 11184810);
      } else {
         var0.drawStringWithShadow("§e" + var2.getName(), (float)var7, (float)(var6 + 1), 16777045);
         var0.drawStringWithShadow(var3 + (var3 == 1 ? " pack" : " packs"), (float)var7, (float)(var6 + 12), 11184810);
      }
   }
}
