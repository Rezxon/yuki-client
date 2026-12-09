package com.cheatbreaker.client.util;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import javax.swing.JOptionPane;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.src.HttpUtils;

public class ClientCrashReporter {
   public static void method_679(StackTraceElement[] var0) {
      try {
         GameSettings var1 = Config.getGameSettings();
         String var2 = CheatBreaker.getInstance().getGlobalSettings().string;
         String var3 = method_676(var0);
         byte[] var4 = var3.getBytes("ASCII");
         HashMap var5 = new HashMap();
         String var6 = HttpUtils.post(var2, var5, var4);
         if (var6 != null) {
            StringSelection var7 = new StringSelection(var6);
            Clipboard var8 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var8.setContents(var7, (ClipboardOwner)null);
            new Thread(
                  () -> JOptionPane.showMessageDialog(
                        (Component)null,
                        "Your client has crashed. \n\nPlease use the following code (also copied to your clipboard) when submitting a bug report: " + var6,
                        "Something went wrong (Closing in 5 seconds)",
                        2
                     )
               )
               .start();
         }

         Thread.sleep(6000L);
      } catch (Exception var91) {
         Config.dbg(var91.getClass().getName() + ": " + var91.getMessage());
      }
   }

   private static String method_676(StackTraceElement[] var0) {
      StringBuilder var1 = new StringBuilder();
      var1.append("Yuki client Version: ").append(CheatBreaker.method_348()).append("/").append(CheatBreaker.method_351()).append("\n\n");
      var1.append("\n");
      var1.append("\n\n");
      var1.append("= [ StackTrace ] =\n");

      for (StackTraceElement var5 : var0) {
         var1.append("\n").append(var5);
      }

      var1.append("\n\n");
      GameSettings var8 = Minecraft.getMinecraft().gameSettings;
      if (Minecraft.getMinecraft().getSession() != null) {
         var1.append("= [ User Info ] =\n");
         var1.append("Username: ").append(Minecraft.getMinecraft().getSession().getUsername()).append("\n");
         var1.append("UUID: ").append(Minecraft.getMinecraft().getSession().getPlayerID()).append("\n\n");
      }

      var1.append("= [ Options.txt ] =\n");

      try {
         BufferedReader var9x = new BufferedReader(new FileReader(var8.optionsFile));

         String var10;
         while ((var10 = var9x.readLine()) != null) {
            if (!var10.startsWith("stream") && !var10.startsWith("key_") && !var10.startsWith("soundCategory")) {
               var1.append(var10).append("\n");
            }
         }
      } catch (IOException var91) {
         var91.printStackTrace();
      }

      var1.append("\n= [ OptionsOF.txt ] =\n");

      try {
         BufferedReader var9 = new BufferedReader(new FileReader(var8.optionsFileOF));

         String var10;
         while ((var10 = var9.readLine()) != null) {
            if (!var10.startsWith("ofAnimated")) {
               var1.append(var10 + "\n");
            }
         }
      } catch (IOException var8x) {
         var8x.printStackTrace();
      }

      return var1.toString();
   }

   private static String method_677(CrashReport var0) {
      return "Unknown";
   }

   public static void method_678(CrashReportCategory var0) {
      String var1 = "[";

      for (Setting var3 : CheatBreaker.getInstance().getGlobalSettings().settingsList) {
         if (!var3.getLabel().equals("label")) {
            var1 = var1 + var3.getLabel() + "=" + var3.getValue() + ", ";
         }
      }

      var0.addCrashSection("Global Settings", var1 + "]");

      for (AbstractModule var7 : CheatBreaker.getInstance().getModuleManager().modules) {
         String var4 = "[";

         for (Setting var6 : var7.getSettingsList()) {
            if (!var6.getLabel().equals("label")) {
               var4 = var4 + var6.getLabel() + "=" + var6.getValue() + (var7.getSettingsList().indexOf(var6) == var7.getSettingsList().size() - 1 ? "" : ", ");
            }
         }

         var0.addCrashSection(var7.getName() + " options", var4 + "]");
      }

      var0.addCrashSection("OpenGlVersion", "" + Config.openGlVersion);
      var0.addCrashSection("OpenGlRenderer", "" + Config.openGlRenderer);
      var0.addCrashSection("OpenGlVendor", "" + Config.openGlVendor);
      var0.addCrashSection("CpuCount", "" + Config.getAvailableProcessors());
   }
}
