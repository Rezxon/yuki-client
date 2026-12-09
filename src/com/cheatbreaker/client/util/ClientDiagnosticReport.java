package com.cheatbreaker.client.util;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.src.FileUploadThread;
import net.minecraft.src.IFileUploadListener;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class ClientDiagnosticReport {
   public static void method_325(String description) {
      try {
         String var1 = CheatBreaker.getInstance().getGlobalSettings().string2;
         String var2 = getWebAPIInfo(description);
         byte[] var3 = var2.getBytes("ASCII");
         IFileUploadListener var4 = (var0x, var1x, var2x) -> method_324();
         HashMap var5 = new HashMap();
         var5.put("OF-Version", Config.getVersion());
         FileUploadThread var6 = new FileUploadThread(var1, var5, var3, var4);
         var6.setPriority(10);
         var6.start();
         Thread.sleep(1000L);
      } catch (InterruptedException | UnsupportedEncodingException var71) {
         var71.printStackTrace();
      }
   }

   private static String getWebAPIInfo(String description) {
      Runtime runtime = Runtime.getRuntime();
      long maxMemory = runtime.maxMemory();
      long totalMemory = runtime.totalMemory();
      long freeMemory = runtime.freeMemory();
      long maxMemDiv = maxMemory / 1024L / 1024L;
      long totalMemDiv = totalMemory / 1024L / 1024L;
      long freeMemDiv = freeMemory / 1024L / 1024L;
      StringBuilder descriptionBuilder = new StringBuilder();
      descriptionBuilder.append("OptiFine Version: ").append(Config.getVersion()).append("\n\n");
      descriptionBuilder.append("Yuki client Version: ").append(CheatBreaker.method_348() + "/" + CheatBreaker.method_351()).append("\n\n");
      descriptionBuilder.append("= [ Description ] =\n");
      descriptionBuilder.append(description + "\n\n");
      descriptionBuilder.append("= [ User Info ] =\n");
      if (Minecraft.getMinecraft().getSession() != null) {
         try {
            descriptionBuilder.append("User: " + Minecraft.getMinecraft().getSession().getUsername() + "\n");
            descriptionBuilder.append("UUID: " + Minecraft.getMinecraft().getSession().getPlayerID() + "\n\n");
         } catch (Exception var231) {
            var231.printStackTrace();
         }
      }

      descriptionBuilder.append("= [ System Info ] =\n");
      descriptionBuilder.append("OpenGlVersion: " + Config.openGlVersion + "\n");
      descriptionBuilder.append("OpenGlRenderer: " + Config.openGlRenderer + "\n");
      descriptionBuilder.append("OpenGlVendor: " + Config.openGlVendor + "\n");
      descriptionBuilder.append("CpuCount: " + Config.getAvailableProcessors() + "\n");
      descriptionBuilder.append(
         "OS: " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version") + "\n"
      );
      descriptionBuilder.append("Java: " + System.getProperty("java.version") + ", " + System.getProperty("java.vendor") + "\n");
      descriptionBuilder.append(
         "Java VM: " + System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor") + "\n"
      );
      descriptionBuilder.append(
         "Memory: "
            + freeMemory
            + " bytes ("
            + freeMemDiv
            + " MB) / "
            + totalMemory
            + " bytes ("
            + totalMemDiv
            + " MB) up to "
            + maxMemory
            + " bytes ("
            + maxMemDiv
            + " MB)\n"
      );
      descriptionBuilder.append("JVM Flags: " + getWebAPIInfo() + "\n\n");
      descriptionBuilder.append("= [ Module Settings ] =").append("\n");

      for (AbstractModule var16 : CheatBreaker.getInstance().getModuleManager().modules) {
         String var17 = "";

         for (Setting var19 : var16.getSettingsList()) {
            if (!var19.getLabel().equals("label")) {
               var17 = var17
                  + var19.getLabel()
                  + "="
                  + var19.getValue()
                  + (var16.getSettingsList().indexOf(var19) == var16.getSettingsList().size() - 1 ? "" : ", ");
            }
         }

         descriptionBuilder.append(var16.getName() + ": [" + var17 + "]\n");
      }

      descriptionBuilder.append("\n= [ Global Settings ] =").append("\n");
      String var23 = "";
      List settingsList = CheatBreaker.getInstance().getGlobalSettings().settingsList;

      for (Setting var27 : (Iterable<Setting>)(Iterable)settingsList) {
         if (!var27.getLabel().equals("label")) {
            var23 = var23 + var27.getLabel() + "=" + var27.getValue() + (settingsList.indexOf(var27) == settingsList.size() - 1 ? "" : ", ");
         }
      }

      descriptionBuilder.append("Global: [" + var23 + "]\n\n");
      GameSettings var26 = Minecraft.getMinecraft().gameSettings;
      descriptionBuilder.append("= [ Options.txt ] =\n");

      try {
         BufferedReader var28 = new BufferedReader(new FileReader(var26.optionsFile));

         String var29;
         while ((var29 = var28.readLine()) != null) {
            if (!var29.startsWith("stream") && !var29.startsWith("key_") && !var29.startsWith("soundCategory")) {
               descriptionBuilder.append(var29 + "\n");
            }
         }
      } catch (IOException var25) {
         var25.printStackTrace();
      }

      descriptionBuilder.append("\n= [ OptionsOF.txt ] =\n");

      try {
         BufferedReader var28 = new BufferedReader(new FileReader(var26.optionsFileOF));

         String var29;
         while ((var29 = var28.readLine()) != null) {
            if (!var29.startsWith("ofAnimated")) {
               descriptionBuilder.append(var29 + "\n");
            }
         }
      } catch (IOException var24) {
         var24.printStackTrace();
      }

      return descriptionBuilder.toString();
   }

   private static void method_324() {
      Minecraft.getMinecraft().thePlayer.addChatMessage(new ChatComponentText(EnumChatFormatting.GREEN + "Uploaded debug info."));
      if ((Boolean)CheatBreaker.getInstance().getGlobalSettings().guiBlur.getValue()) {
         Minecraft.getMinecraft().entityRenderer.method_142();
      }

      Minecraft.getMinecraft().displayGuiScreen((GuiScreen)null);
   }

   private static String getWebAPIInfo() {
      RuntimeMXBean var0 = ManagementFactory.getRuntimeMXBean();
      List var1 = var0.getInputArguments();
      int var2 = 0;
      StringBuilder var3 = new StringBuilder();

      for (String var5 : (Iterable<String>)(Iterable)var1) {
         if (var5.startsWith("-X")) {
            if (var2++ > 0) {
               var3.append(" ");
            }

            var3.append(var5);
         }
      }

      return String.format("%d total; %s", var2, var3.toString());
   }
}
