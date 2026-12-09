package cbloader;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.jar.JarFile;

public final class CBAgent {
   static PrintWriter out;
   static final AtomicInteger total = new AtomicInteger();
   static final AtomicInteger game = new AtomicInteger();
   static final AtomicInteger errors = new AtomicInteger();
   static volatile boolean mcSeen;
   static final String MC = "net/minecraft/client/Minecraft";

   static synchronized void log(String var0) {
      String var1 = "[CBLoader " + new SimpleDateFormat("HH:mm:ss.SSS").format(new Date()) + "] " + var0;
      System.out.println(var1);
      if (out != null) {
         out.println(var1);
         out.flush();
      }
   }

   static boolean scrambled(String var0) {
      if (var0 != null && var0.length() >= 8) {
         int var1 = var0.indexOf(36);
         int var2 = var1 < 0 ? var0.length() : var1;
         if (var2 < 8) {
            return false;
         } else {
            for (int var3 = 0; var3 < var2; var3++) {
               char var4 = var0.charAt(var3);
               if (var4 != 'I' && var4 != 'l') {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static void premain(String var0, Instrumentation var1) {
      try {
         out = new PrintWriter(new FileWriter("cbloader.log", false), true);
      } catch (Throwable var12) {
      }

      log("Stage 3a agent starting (libs/AT/mixin groups are opt-in)");
      log(
         "java.version="
            + System.getProperty("java.version")
            + " vm="
            + System.getProperty("java.vm.name")
            + " classVersion="
            + System.getProperty("java.class.version")
            + " os="
            + System.getProperty("os.name")
      );
      log("retransform supported=" + var1.isRetransformClassesSupported() + " cwd=" + new File(".").getAbsolutePath());
      var1.addTransformer(new ClassFileTransformer() {
         @Override
         public byte[] transform(ClassLoader var1, String var2, Class<?> var3, ProtectionDomain var4, byte[] var5) {
            try {
               CBAgent.total.incrementAndGet();
               if (var2 != null && CBAgent.scrambled(var2)) {
                  CBAgent.game.incrementAndGet();
                  if (!CBAgent.mcSeen && var2.equals("net/minecraft/client/Minecraft")) {
                     CBAgent.mcSeen = true;
                     CBAgent.log("Minecraft main class loaded by " + var1);
                  }
               }
            } catch (Throwable var7) {
               CBAgent.errors.incrementAndGet();
            }

            return null;
         }
      });
      Runtime.getRuntime()
         .addShutdownHook(
            new Thread() {
               @Override
               public void run() {
                  CBAgent.log(
                     "exit: classesSeen="
                        + CBAgent.total
                        + " cbGameClasses="
                        + CBAgent.game
                        + " minecraftMainSeen="
                        + CBAgent.mcSeen
                        + " errors="
                        + CBAgent.errors
                        + (System.getProperty("cbloader.libs") != null ? " atMembersWidened=" + AccessTx.applied : "")
                  );
               }
            }
         );
      String var2 = System.getProperty("cbloader.probe");
      if (var2 != null) {
         try {
            Probe.run(var2, var1);
         } catch (Throwable var14) {
            log("PROBE CRASHED: " + var14);
            var14.printStackTrace(out != null ? out : new PrintWriter(System.out));
         }
      }

      ArrayList var3 = new ArrayList();
      String var4 = System.getProperty("cbloader.libs");
      if (var4 != null) {
         try {
            File[] var5 = new File(var4).listFiles();
            if (var5 != null) {
               Arrays.sort(var5, new Comparator<File>() {
                  public int compare(File var1, File var2) {
                     int var3 = var1.getName().contains("standins") ? 0 : 1;
                     int var4 = var2.getName().contains("standins") ? 0 : 1;
                     return var3 != var4 ? var3 - var4 : var1.getName().compareTo(var2.getName());
                  }
               });

               for (File var9 : var5) {
                  if (var9.getName().endsWith(".jar")) {
                     var1.appendToSystemClassLoaderSearch(new JarFile(var9));
                     var3.add(var9);
                     log("libs: appended " + var9.getName());
                     if (var9.getName().toLowerCase().contains("unimixins") && System.getProperty("cbloader.mixin") == null) {
                        System.setProperty("cbloader.mixin", var9.getAbsolutePath());
                        Probe.appended = true;
                     }
                  }
               }
            }

            if (!"false".equals(System.getProperty("cbloader.at"))) {
               AccessTx.install(var1);
            }
         } catch (Throwable var13) {
            log("LIBS FAILED: " + var13);
         }
      }

      String var15 = System.getProperty("cbloader.groups");
      if (var15 != null && !var15.isEmpty()) {
         StringBuilder var16 = new StringBuilder(System.getProperty("cbloader.mixinconfigs", ""));

         for (String var10 : var15.split(",")) {
            if (var16.length() > 0) {
               var16.append(',');
            }

            var16.append("cbmixins/").append(var10.trim()).append(".json");
         }

         System.setProperty("cbloader.mixinconfigs", var16.toString());
      }

      String var17 = System.getProperty("cbloader.mixin");
      if (var17 != null) {
         try {
            if (!Probe.appended) {
               var1.appendToSystemClassLoaderSearch(new JarFile(var17));
               Probe.appended = true;
            }

            String var19 = System.getProperty("cbloader.mixinconfigs", "");
            MixinBoot.run(var1, var19.split(","));
         } catch (Throwable var11) {
            log("MIXIN BOOT FAILED: " + var11);
            StringWriter var21 = new StringWriter();
            var11.printStackTrace(new PrintWriter(var21));
            log(var21.toString());
         }
      }

      if ("true".equals(System.getProperty("cbloader.audit"))) {
         Audit.start(var3);
      }

      log("agent ready" + (var17 == null ? "; game continues unmodified" : "; mixin mode (no mixin configs registered = game still unmodified)"));
   }
}
