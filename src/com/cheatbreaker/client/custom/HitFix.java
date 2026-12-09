package com.cheatbreaker.client.custom;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.client.C17PacketCustomPayload;

public final class HitFix {
   private static final File CONFIG = new File("hitfix-cb.properties");
   private static volatile boolean enabled;
   private static volatile String lastError;
   private static boolean sawFrame;
   private static boolean sawTick;
   private static boolean sawPackets;
   private static Object activeNetwork;
   private static Object announced;
   private static boolean comboWasDown;
   private static boolean hotkeyBroken;

   private HitFix() {
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static String getLastError() {
      return lastError;
   }

   public static void setEnabled(boolean var0) {
      enabled = var0;
      if (var0) {
         lastError = null;
      }

      log(var0 ? "Enabled from menu" : "Disabled from menu");

      try {
         FileOutputStream var1 = new FileOutputStream(CONFIG);

         try {
            Properties var2 = new Properties();
            var2.setProperty("enabled", String.valueOf(var0));
            var2.store(var1, "HitFix (Yuki) - toggled from the hidden menu");
         } catch (Throwable var5) {
            try {
               var1.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }

            throw var5;
         }

         var1.close();
      } catch (Throwable var6) {
         log("Could not save " + CONFIG + ": " + var6);
      }
   }

   public static void beforeFrame(Minecraft var0) {
      if (!hotkeyBroken) {
         try {
            checkHotkey(var0);
         } catch (Throwable var2) {
            hotkeyBroken = true;
            log("Hotkey disabled after error: " + var2);
         }
      }

      if (enabled) {
         if (!sawFrame) {
            sawFrame = true;
            log("Frame hook is executing");
         }

         drain(var0);
      }
   }

   public static void beforeTick(Minecraft var0) {
      if (enabled) {
         if (!sawTick) {
            sawTick = true;
            log("Tick hook is executing");
         }

         drain(var0);
      }
   }

   public static void afterTick(Minecraft var0) {
      if (enabled) {
         try {
            NetHandlerPlayClient var1 = var0.getNetHandler();
            if (var1 == null || var0.thePlayer == null) {
               announced = null;
               return;
            }

            if (var1 == announced) {
               return;
            }

            var1.addToSendQueue(new C17PacketCustomPayload("REGISTER", "1337".getBytes(StandardCharsets.UTF_8)));
            var1.addToSendQueue(new C17PacketCustomPayload("1337", "HitFix/1.0".getBytes(StandardCharsets.UTF_8)));
            announced = var1;
            log("Sent original HitFix/1.0 plugin-channel announcement");
         } catch (Throwable var2) {
            disable(var2);
         }
      }
   }

   private static void checkHotkey(Minecraft var0) {
      HiddenUi.checkHotkey(var0);
   }

   private static void drain(Minecraft var0) {
      try {
         if (!var0.isCallingFromMinecraftThread()) {
            return;
         }

         if (var0.theWorld == null || var0.thePlayer == null) {
            activeNetwork = null;
            return;
         }

         GuiScreen var1 = var0.currentScreen;
         if (var0.isSingleplayer() && var1 != null && var1.doesGuiPauseGame()) {
            return;
         }

         NetHandlerPlayClient var2 = var0.getNetHandler();
         if (var2 == null) {
            return;
         }

         NetworkManager var3 = var2.getNetworkManager();
         if (var3 == null || !var3.isChannelOpen()) {
            return;
         }

         var3.processReceivedPackets();
         if (var3 != activeNetwork) {
            activeNetwork = var3;
            log("Per-frame packet drain is active on a world connection");
         }

         if (!sawPackets) {
            sawPackets = true;
            log("Packet drain executed");
         }
      } catch (Throwable var4) {
         disable(var4);
      }
   }

   private static void disable(Throwable var0) {
      enabled = false;
      lastError = String.valueOf(var0);
      log("DISABLED after error: " + var0);
   }

   public static synchronized void log(String var0) {
      System.out.println("[HitFix-CB] " + var0);
   }

   static {
      boolean var0 = Boolean.parseBoolean(System.getProperty("hitfix.enabled", "true"));
      if (var0) {
         try {
            FileInputStream var1 = new FileInputStream(CONFIG);

            try {
               Properties var2 = new Properties();
               var2.load(var1);
               var0 = Boolean.parseBoolean(var2.getProperty("enabled", "true"));
            } catch (Throwable var5) {
               try {
                  var1.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }

               throw var5;
            }

            var1.close();
         } catch (Throwable var6) {
         }
      }

      enabled = var0;
   }
}
