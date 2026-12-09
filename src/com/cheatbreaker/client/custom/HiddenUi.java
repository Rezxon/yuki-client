package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.ui.element.module.ModulesGuiButtonElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;
import com.cheatbreaker.client.util.ClientRef;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public final class HiddenUi {
   private static final int KEY_BACKSLASH = 43;
   private static final int KEY_RSHIFT = 54;
   private static volatile boolean armed;
   private static boolean comboWasDown;
   private static volatile long lastClosed;
   private static Field buttonListField;

   private HiddenUi() {
   }

   public static String title1(Object var0, String var1) {
      return var0 instanceof HitFixMenu ? "| HIDDEN " : var1;
   }

   public static String title2(Object var0, String var1) {
      return var0 instanceof HitFixMenu ? "MENU" : var1;
   }

   public static int title2X(Object var0, int var1) {
      try {
         CBFontRenderer var2 = ClientRef.cb.playBold18px;
         return var1 + var2.getStringWidth(title1(var0, "| YUKI ")) - var2.getStringWidth("| CHEAT");
      } catch (Throwable var3) {
         return var1;
      }
   }

   public static void afterInit(Object var0) {
      armed = false;

      try {
         if (buttonListField == null) {
            Field var1 = CBModulesGui.class.getDeclaredField("buttons");
            var1.setAccessible(true);
            buttonListField = var1;
         }

         List var6 = (List)buttonListField.get(var0);
         Iterator var2 = var6.iterator();

         while (var2.hasNext()) {
            Object var3 = var2.next();
            if (var3 instanceof ModulesGuiButtonElement) {
               String var4 = ((ModulesGuiButtonElement)var3).displayString;
               if ("cog-64.png".equals(var4) || "profiles-64.png".equals(var4)) {
                  var2.remove();
               }
            }
         }
      } catch (Throwable var5) {
         var5.printStackTrace();
      }
   }

   public static void onClosed() {
      lastClosed = System.currentTimeMillis();
   }

   public static void poll() {
      if (!Keyboard.isKeyDown(43) && !Keyboard.isKeyDown(54)) {
         armed = true;
      }
   }

   public static boolean closeCombo(int var0) {
      return !armed ? false : var0 == 43 && Keyboard.isKeyDown(54) || var0 == 54 && Keyboard.isKeyDown(43);
   }

   public static void checkHotkey(Minecraft var0) {
      boolean var1 = Keyboard.isKeyDown(43) && Keyboard.isKeyDown(54);
      boolean var2 = var1 && !comboWasDown;
      comboWasDown = var1;
      if (var2) {
         GuiScreen var3 = var0.currentScreen;
         if (!(var3 instanceof HitFixMenu)) {
            if (var3 == null || var0.theWorld == null) {
               var0.displayGuiScreen(new HitFixMenu(var3));
            } else if (var3 instanceof CBModulesGui) {
               var0.displayGuiScreen(new HitFixMenu(null));
            }
         }
      }
   }

   public static boolean blockRegularMenu(Minecraft var0) {
      return Keyboard.isKeyDown(43) || var0.currentScreen instanceof HitFixMenu || System.currentTimeMillis() - lastClosed < 300L;
   }
}
