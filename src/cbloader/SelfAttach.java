package cbloader;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;

public final class SelfAttach {
   public static void go() {
      if (System.getProperty("cbloader.started") == null) {
         if (!"false".equals(System.getProperty("cbloader.selfattach"))) {
            try {
               File var0 = new File(SelfAttach.class.getProtectionDomain().getCodeSource().getLocation().toURI());
               String var12 = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
               String var13 = System.getProperty("java.home")
                  + File.separator
                  + "bin"
                  + File.separator
                  + (System.getProperty("os.name").toLowerCase().contains("win") ? "java.exe" : "java");
               ProcessBuilder var3 = new ProcessBuilder(
                  var13, "-Dcbloader.helper=true", "-cp", var0.getAbsolutePath(), "cbloader.AttachHelper", var12, var0.getAbsolutePath()
               );
               var3.redirectErrorStream(true);
               Process var4 = var3.start();
               InputStream var5 = var4.getInputStream();
               StringBuilder var6 = new StringBuilder();
               byte[] var7 = new byte[4096];

               int var8;
               while ((var8 = var5.read(var7)) > 0) {
                  var6.append(new String(var7, 0, var8));
               }

               int var9 = var4.waitFor();
               if (var9 != 0) {
                  throw new RuntimeException("helper exit " + var9 + ": " + var6.toString().trim());
               }

               System.out.println("[CBLoader] self-attached from " + var0.getName());
            } catch (Throwable var11) {
               Throwable var1 = var11.getCause() != null ? var11.getCause() : var11;
               System.out.println("[CBLoader] SELF-ATTACH FAILED (" + var1 + "); add -javaagent:<this jar> to the JVM args instead");

               try {
                  PrintWriter var2 = new PrintWriter(new FileWriter("cbloader-selfattach-error.log"));
                  var1.printStackTrace(var2);
                  var2.close();
               } catch (Throwable var10) {
               }
            }
         }
      }
   }
}
