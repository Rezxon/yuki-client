package cbloader;

import cbloader.hooks.HookTransformer;
import java.io.File;
import java.lang.instrument.Instrumentation;

public final class Boot {
   public static void agentmain(String var0, Instrumentation var1) {
      premain(var0, var1);
   }

   public static void premain(String var0, Instrumentation var1) {
      if (System.getProperty("cbloader.started") == null) {
         System.setProperty("cbloader.started", "true");

         try {
            if (System.getProperty("cbloader.libs") == null) {
               File var2 = new File(Boot.class.getProtectionDomain().getCodeSource().getLocation().toURI());
               File var3 = new File(var2.getParentFile(), "libs");
               boolean var4 = false;
               String[] var5 = var3.list();
               if (var5 != null) {
                  for (String var9 : var5) {
                     if (var9.toLowerCase().contains("unimixins")) {
                        var4 = true;
                     }
                  }
               }

               if (var4) {
                  System.setProperty("cbloader.libs", var3.getAbsolutePath());
               }
            }
         } catch (Throwable var11) {
            System.out.println("[CBHooks] libs autodetect failed: " + var11);
         }

         CBAgent.premain(var0, var1);
         if (!"false".equals(System.getProperty("cbloader.hooks"))) {
            try {
               var1.addTransformer(new HookTransformer());
               System.out.println("[CBHooks] transformer installed");
            } catch (Throwable var10) {
               System.out.println("[CBHooks] install failed: " + var10);
            }
         } else {
            System.out.println("[CBHooks] disabled");
         }
      }
   }
}
