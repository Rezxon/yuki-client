package net.minecraft.crash;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.websocket.client.WSPacketClientCrashReport;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import javax.swing.JOptionPane;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.src.HttpUtils;
import net.minecraft.util.ReportedException;
import net.minecraft.world.gen.layer.IntCache;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CrashReport {
   private static final Logger logger = LogManager.getLogger();
   private final String description;
   private final Throwable cause;
   private final CrashReportCategory theReportCategory = new CrashReportCategory(this, "System Details");
   private final List crashReportSections = new ArrayList();
   private File crashReportFile;
   private boolean field_85059_f = true;
   private StackTraceElement[] stacktrace = new StackTraceElement[0];
   private boolean reported = false;

   public CrashReport(String par1Str, Throwable par2Throwable) {
      this.description = par1Str;
      this.cause = par2Throwable;
      this.populateEnvironment();
   }

   private void populateEnvironment() {
      this.theReportCategory.addCrashSectionCallable("Minecraft Version", new Callable() {
         public String call() {
            return "1.7.10";
         }
      });
      this.theReportCategory.addCrashSectionCallable("Operating System", new Callable() {
         public String call() {
            return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
         }
      });
      this.theReportCategory.addCrashSectionCallable("Java Version", new Callable() {
         public String call() {
            return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
         }
      });
      this.theReportCategory.addCrashSectionCallable("Java VM Version", new Callable() {
         public String call() {
            return System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
         }
      });
      this.theReportCategory.addCrashSectionCallable("Memory", new Callable() {
         public String call() {
            Runtime var1 = Runtime.getRuntime();
            long var2 = var1.maxMemory();
            long var4 = var1.totalMemory();
            long var6 = var1.freeMemory();
            long var8 = var2 / 1024L / 1024L;
            long var10 = var4 / 1024L / 1024L;
            long var12 = var6 / 1024L / 1024L;
            return var6 + " bytes (" + var12 + " MB) / " + var4 + " bytes (" + var10 + " MB) up to " + var2 + " bytes (" + var8 + " MB)";
         }
      });
      this.theReportCategory.addCrashSectionCallable("JVM Flags", new Callable() {
         public String call() {
            RuntimeMXBean var1 = ManagementFactory.getRuntimeMXBean();
            List var2 = var1.getInputArguments();
            int var3 = 0;
            StringBuilder var4 = new StringBuilder();

            for (String var6 : (Iterable<String>)(Iterable)var2) {
               if (var6.startsWith("-X")) {
                  if (var3++ > 0) {
                     var4.append(" ");
                  }

                  var4.append(var6);
               }
            }

            return String.format("%d total; %s", var3, var4.toString());
         }
      });
      this.theReportCategory.addCrashSectionCallable("AABB Pool Size", new Callable() {
         public String call() {
            byte var1 = 0;
            int var2 = 56 * var1;
            int var3 = var2 / 1024 / 1024;
            byte var4 = 0;
            int var5 = 56 * var4;
            int var6 = var5 / 1024 / 1024;
            return var1 + " (" + var2 + " bytes; " + var3 + " MB) allocated, " + var4 + " (" + var5 + " bytes; " + var6 + " MB) used";
         }
      });
      this.theReportCategory.addCrashSectionCallable("IntCache", new Callable() {
         public String call() throws SecurityException, NoSuchFieldException, IllegalAccessException, IllegalArgumentException {
            return IntCache.getCacheSizes();
         }
      });
   }

   public String getDescription() {
      return this.description == null ? "Unknown" : this.description;
   }

   public Throwable getCrashCause() {
      return this.cause;
   }

   public void getSectionsInStringBuilder(StringBuilder par1StringBuilder) {
      if ((this.stacktrace == null || this.stacktrace.length <= 0) && this.crashReportSections.size() > 0) {
         this.stacktrace = ArrayUtils.subarray(((CrashReportCategory)this.crashReportSections.get(0)).func_147152_a(), 0, 1);
      }

      if (this.stacktrace != null && this.stacktrace.length > 0) {
         par1StringBuilder.append("-- Head --\n");
         par1StringBuilder.append("Stacktrace:\n");

         for (StackTraceElement var5 : this.stacktrace) {
            par1StringBuilder.append("\t").append("at ").append(var5.toString());
            par1StringBuilder.append("\n");
         }

         par1StringBuilder.append("\n");
      }

      this.theReportCategory.appendToStringBuilder(par1StringBuilder);
   }

   public String getCauseStackTraceOrString() {
      StringWriter var1 = null;
      PrintWriter var2 = null;
      Throwable var3 = this.cause;
      if (var3.getMessage() == null) {
         if (var3 instanceof NullPointerException) {
            var3 = new NullPointerException(this.description);
         } else if (var3 instanceof StackOverflowError) {
            var3 = new StackOverflowError(this.description);
         } else if (var3 instanceof OutOfMemoryError) {
            var3 = new OutOfMemoryError(this.description);
         }

         var3.setStackTrace(this.cause.getStackTrace());
      }

      String var4 = var3.toString();

      try {
         var1 = new StringWriter();
         var2 = new PrintWriter(var1);
         var3.printStackTrace(var2);
         var4 = var1.toString();
      } catch (Throwable var6) {
         IOUtils.closeQuietly((Writer)var1);
         IOUtils.closeQuietly((Writer)var2);
         throw var6;
      }

      IOUtils.closeQuietly((Writer)var1);
      IOUtils.closeQuietly((Writer)var2);
      return var4;
   }

   public String getCompleteReport() {
      if (!this.reported) {
         this.reported = true;
      }

      StringBuilder var1 = new StringBuilder();
      var1.append("---- Minecraft Crash Report ----\n");
      var1.append("// ");
      var1.append(getWittyComment());
      var1.append("\n\n");
      var1.append("Time: ");
      var1.append(new SimpleDateFormat().format(new Date()));
      var1.append("\n");
      var1.append("Description: ");
      var1.append(this.description);
      var1.append("\n\n");
      var1.append(this.getCauseStackTraceOrString());
      var1.append("\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n");

      for (int var2 = 0; var2 < 87; var2++) {
         var1.append("-");
      }

      var1.append("\n\n");
      this.getSectionsInStringBuilder(var1);
      return var1.toString();
   }

   public File getFile() {
      return this.crashReportFile;
   }

   public boolean saveToFile(File par1) {
      if (this.crashReportFile != null) {
         return false;
      } else {
         if (par1.getParentFile() != null) {
            par1.getParentFile().mkdirs();
         }

         try {
            FileWriter var2 = new FileWriter(par1);
            var2.write(this.getCompleteReport());
            var2.close();
            this.crashReportFile = par1;
            return true;
         } catch (Throwable var3) {
            logger.error("Could not save crash report to " + par1, var3);
            return false;
         }
      }
   }

   public CrashReportCategory getCategory() {
      return this.theReportCategory;
   }

   public CrashReportCategory makeCategory(String par1Str) {
      return this.makeCategoryDepth(par1Str, 1);
   }

   public CrashReportCategory makeCategoryDepth(String par1Str, int par2) {
      CrashReportCategory var3 = new CrashReportCategory(this, par1Str);
      if (this.field_85059_f) {
         int var4 = var3.getPrunedStackTrace(par2);
         StackTraceElement[] var5 = this.cause.getStackTrace();
         StackTraceElement var6 = null;
         StackTraceElement var7 = null;
         int var8 = var5.length - var4;
         if (var8 < 0) {
            System.out.println("Negative index in crash report handler (" + var5.length + "/" + var4 + ")");
         }

         if (var5 != null && 0 <= var8 && var8 < var5.length) {
            var6 = var5[var8];
            if (var5.length + 1 - var4 < var5.length) {
               var7 = var5[var5.length + 1 - var4];
            }
         }

         this.field_85059_f = var3.firstTwoElementsOfStackTraceMatch(var6, var7);
         if (var4 > 0 && !this.crashReportSections.isEmpty()) {
            CrashReportCategory var9 = (CrashReportCategory)this.crashReportSections.get(this.crashReportSections.size() - 1);
            var9.trimStackTraceEntriesFromBottom(var4);
         } else if (var5 != null && var5.length >= var4 && 0 <= var8 && var8 < var5.length) {
            this.stacktrace = new StackTraceElement[var8];
            System.arraycopy(var5, 0, this.stacktrace, 0, this.stacktrace.length);
         } else {
            this.field_85059_f = false;
         }
      }

      this.crashReportSections.add(var3);
      return var3;
   }

   private static String getWittyComment() {
      String[] var0 = new String[]{
         "Who set us up the TNT?",
         "Everything's going to plan. No, really, that was supposed to happen.",
         "Uh... Did I do that?",
         "Oops.",
         "Why did you do that?",
         "I feel sad now :(",
         "My bad.",
         "I'm sorry, Dave.",
         "I let you down. Sorry :(",
         "On the bright side, I bought you a teddy bear!",
         "Daisy, daisy...",
         "Oh - I know what I did wrong!",
         "Hey, that tickles! Hehehe!",
         "I blame Dinnerbone.",
         "You should try our sister game, Minceraft!",
         "Don't be sad. I'll do better next time, I promise!",
         "Don't be sad, have a hug! <3",
         "I just don't know what went wrong :(",
         "Shall we play a game?",
         "Quite honestly, I wouldn't worry myself about that.",
         "I bet Cylons wouldn't have this problem.",
         "Sorry :(",
         "Surprise! Haha. Well, this is awkward.",
         "Would you like a cupcake?",
         "Hi. I'm Minecraft, and I'm a crashaholic.",
         "Ooh. Shiny.",
         "This doesn't make any sense!",
         "Why is it breaking :(",
         "Don't do that.",
         "Ouch. That hurt :(",
         "You're mean.",
         "This is a token for 1 free hug. Redeem at your nearest Mojangsta: [~~HUG~~]",
         "There are four lights!",
         "But it works on my machine."
      };

      try {
         return var0[(int)(System.nanoTime() % (long)var0.length)];
      } catch (Throwable var2) {
         return "Witty comment unavailable :(";
      }
   }

   public static CrashReport makeCrashReport(Throwable par0Throwable, String par1Str) {
      try {
         StringBuilder var3 = new StringBuilder();
         var3.append(par0Throwable.getClass().getSimpleName()).append(": ").append(par0Throwable.getLocalizedMessage());

         for (StackTraceElement var7 : par0Throwable.getStackTrace()) {
            var3.append("\n").append("\t").append("at ").append(var7);
         }

         UUID var17 = UUID.randomUUID();
         Runtime var18 = Runtime.getRuntime();
         long var19 = var18.maxMemory() / 1024L / 1024L;
         long var8 = var18.totalMemory() / 1024L / 1024L;
         long var10 = var18.freeMemory() / 1024L / 1024L;
         String var12 = var10 + "MB/" + var8 + "MB of " + var19 + "MB";
         WSPacketClientCrashReport var13 = new WSPacketClientCrashReport(
            var17.toString(),
            CheatBreaker.method_348(),
            System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version"),
            var12,
            var3.toString()
         );
         ClientRef.cb.getWebsocket().sentToServer(var13);
         sendCrashReport(
            var17.toString(),
            CheatBreaker.method_348(),
            System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version"),
            var12,
            var3.toString()
         );
         StringSelection var14 = new StringSelection("CB-" + var17.toString());
         Clipboard var15 = Toolkit.getDefaultToolkit().getSystemClipboard();
         var15.setContents(var14, null);
         if (par0Throwable.getClass().getSimpleName().equals("OutOfMemoryError")) {
            new Thread(
                  () -> JOptionPane.showMessageDialog(
                        null,
                        "Your client has ran out of memory.\nYou can increase memory allocation in the launcher. \n\nPlease use the following code (also copied to your clipboard) when submitting a bug report: \n\nCB-"
                           + var17,
                        "Out of Memory",
                        2
                     )
               )
               .start();
         } else {
            new Thread(
                  () -> JOptionPane.showMessageDialog(
                        null,
                        "Your client has crashed. \n\nPlease use the following code (also copied to your clipboard) when submitting a bug report: \n\nCB-"
                           + var17,
                        "Something went wrong",
                        2
                     )
               )
               .start();
         }

         Thread.sleep(4000L);
      } catch (Exception var16) {
      }

      return par0Throwable instanceof ReportedException ? ((ReportedException)par0Throwable).getCrashReport() : new CrashReport(par1Str, par0Throwable);
   }

   private static void sendCrashReport(String crashId, String version, String osInfo, String memoryInfo, String stackTrace) throws IOException {
      StringBuilder descriptionBuilder = new StringBuilder();
      descriptionBuilder.append("OptiFine Version: ").append(Config.getVersion()).append("\n\n");
      descriptionBuilder.append("Yuki client Version: ").append(CheatBreaker.method_348() + "/" + CheatBreaker.method_351()).append("\n\n");
      descriptionBuilder.append("= [ User Info ] =\n");
      if (Minecraft.getMinecraft().getSession() != null) {
         try {
            descriptionBuilder.append("User: " + Minecraft.getMinecraft().getSession().getUsername() + "\n");
            descriptionBuilder.append("UUID: " + Minecraft.getMinecraft().getSession().getPlayerID() + "\n\n");
         } catch (Exception var281) {
            var281.printStackTrace();
         }
      }

      descriptionBuilder.append("= [Crash Info] =\n");
      descriptionBuilder.append("Crash ID: " + crashId);
      descriptionBuilder.append("\nVersion: " + version);
      descriptionBuilder.append("\nOS Info: " + osInfo);
      descriptionBuilder.append("\nMemory Info: " + memoryInfo);
      descriptionBuilder.append("\nStackTrace: " + stackTrace);
      Runtime runtime = Runtime.getRuntime();
      long maxMemory = runtime.maxMemory();
      long totalMemory = runtime.totalMemory();
      long freeMemory = runtime.freeMemory();
      long maxMemDiv = maxMemory / 1024L / 1024L;
      long totalMemDiv = totalMemory / 1024L / 1024L;
      long freeMemDiv = freeMemory / 1024L / 1024L;
      descriptionBuilder.append("\n= [ System Info ] =\n");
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
      descriptionBuilder.append("JVM Flags: " + jvmargs() + "\n\n");
      descriptionBuilder.append("= [ Module Settings ] =").append("\n");

      for (AbstractModule var16 : CheatBreaker.getInstance().getModuleManager().modules) {
         String var17 = "";

         for (Object var191 : var16.getSettingsList()) {
            Setting var19 = (Setting)var191;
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
      List var24 = CheatBreaker.getInstance().getGlobalSettings().settingsList;

      for (Object var271 : var24) {
         Setting var27 = (Setting)var271;
         if (!var27.getLabel().equals("label")) {
            var23 = var23 + var27.getLabel() + "=" + var27.getValue() + (var24.indexOf(var27) == var24.size() - 1 ? "" : ", ");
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
      } catch (IOException var30) {
         var30.printStackTrace();
      }

      descriptionBuilder.append("\n= [ OptionsOF.txt ] =\n");

      try {
         BufferedReader var28 = new BufferedReader(new FileReader(var26.optionsFileOF));

         String var29x;
         while ((var29x = var28.readLine()) != null) {
            if (!var29x.startsWith("ofAnimated")) {
               descriptionBuilder.append(var29x + "\n");
            }
         }
      } catch (IOException var291) {
         var291.printStackTrace();
      }

      byte[] var4x = null;

      try {
         var4x = descriptionBuilder.toString().getBytes("ASCII");
      } catch (Exception var27) {
      }

      HashMap var5 = new HashMap();
      HttpUtils.post(CheatBreaker.getInstance().getGlobalSettings().string, var5, var4x);
   }

   private static String jvmargs() {
      RuntimeMXBean var0 = ManagementFactory.getRuntimeMXBean();
      List<String> var1 = var0.getInputArguments();
      int var2 = 0;
      StringBuilder var3 = new StringBuilder();

      for (String var5 : var1) {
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
