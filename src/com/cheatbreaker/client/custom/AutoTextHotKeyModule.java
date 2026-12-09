package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

public class AutoTextHotKeyModule extends AbstractModule {
   public AutoTextHotKeyModule() {
      super("Auto Text Hot Key");
      this.setDefaultState(true);
      new Setting(this, "label").setValue("Hotkeys");
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/autotext.png"), 42, 42);
      this.setDescription("Allows you to set a key or key combination that will send a command or chat message when pressed.");
      AutoTextStore.load();
      this.addEvent(TickEvent.class, var1 -> this.onTick(var1));
   }

   private static boolean isDown(int var0) {
      try {
         return Keyboard.isKeyDown(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   public void onTick(Object var1) {
      try {
         Minecraft var2 = Minecraft.getMinecraft();
         boolean var3 = this.isIsEditable() && var2 != null && var2.thePlayer != null && var2.currentScreen == null;
         int var4 = 0;

         for (AutoTextStore.Entry var6 : AutoTextStore.entries) {
            boolean var7 = var6.keys.length > 0;

            for (int var11 : var6.keys) {
               if (!isDown(var11)) {
                  var7 = false;
                  break;
               }
            }

            if (var7 && var6.keys.length > var4) {
               var4 = var6.keys.length;
            }
         }

         for (AutoTextStore.Entry var14 : AutoTextStore.entries) {
            boolean var15 = var14.keys.length > 0;

            for (int var21 : var14.keys) {
               if (!isDown(var21)) {
                  var15 = false;
                  break;
               }
            }

            boolean var17 = var15 && !var14.wasDown && var14.keys.length == var4;
            var14.wasDown = var15;
            if (var17 && var3) {
               String var19 = var14.command == null ? "" : var14.command.trim();
               if (var19.length() > 0) {
                  var2.thePlayer.sendChatMessage(var19);
               }
            }
         }
      } catch (Throwable var12) {
         var12.printStackTrace();
      }
   }
}
