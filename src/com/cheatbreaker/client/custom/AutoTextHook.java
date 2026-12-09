package com.cheatbreaker.client.custom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public class AutoTextHook {
   public static boolean handle(Object var0, Object var1) {
      return false;
   }

   public static void open(Object var0) {
      try {
         if (!(var0 instanceof AutoTextHotKeyModule)) {
            return;
         }

         Minecraft var1 = Minecraft.getMinecraft();
         GuiScreen var2 = var1.currentScreen;
         if (var2 instanceof AutoTextHotKeyScreen) {
            return;
         }

         var1.displayGuiScreen(new AutoTextHotKeyScreen(var2));
      } catch (Throwable var3) {
         var3.printStackTrace();
      }
   }
}
