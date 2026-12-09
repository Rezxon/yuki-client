package cbloader;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

final class Audit {
   static void start(final List<File> var0) {
      Thread var1 = new Thread("cbloader-audit") {
         @Override
         public void run() {
            try {
               Audit.run0(var0);
            } catch (Throwable var2) {
               CBAgent.log("AUDIT CRASHED " + var2);
            }
         }
      };
      var1.setDaemon(true);
      var1.start();
   }

   static void run0(List<File> var0) throws Exception {
      ClassLoader var1 = ClassLoader.getSystemClassLoader();
      TreeMap var2 = new TreeMap();
      TreeMap var3 = new TreeMap();
      int var4 = 0;
      int var5 = 0;

      for (File var7 : var0) {
         if (var7.getName().contains("cbmapped") || var7.getName().contains("standins")) {
            JarFile var8 = new JarFile(var7);
            int var9 = 0;
            int var10 = 0;
            Enumeration var11 = var8.entries();

            while (var11.hasMoreElements()) {
               String var12 = ((JarEntry)var11.nextElement()).getName();
               if (var12.endsWith(".class") && !var12.startsWith("META-INF/") && !var12.contains("/mixins/") && !var12.equals("module-info.class")) {
                  String var13 = var12.substring(0, var12.length() - 6).replace('/', '.');

                  try {
                     Class var14 = Class.forName(var13, false, var1);
                     var14.getDeclaredFields();
                     var14.getDeclaredMethods();
                     var14.getDeclaredConstructors();
                     var9++;
                  } catch (Throwable var18) {
                     var10++;
                     String var16 = String.valueOf(var18.getMessage());
                     if (!(var18 instanceof NoClassDefFoundError) && !(var18 instanceof ClassNotFoundException)) {
                        String var25 = var18.getClass().getSimpleName() + ": " + (var16.length() > 110 ? var16.substring(0, 110) : var16);
                        Integer var26 = (Integer)var3.get(var25);
                        var3.put(var25, var26 == null ? 1 : var26 + 1);
                     } else {
                        String var15 = var16.replace('/', '.');
                        List var17 = (List)var2.get(var15);
                        if (var17 == null) {
                           var17 = new ArrayList();
                           var2.put(var15, var17);
                        }

                        var17.add(var13);
                     }
                  }
               }
            }

            var8.close();
            CBAgent.log("AUDIT " + var7.getName() + ": loaded ok=" + var9 + " failed=" + var10);
            var4 += var9;
            var5 += var10;
         }
      }

      CBAgent.log("AUDIT total ok=" + var4 + " failed=" + var5 + "; distinct missing classes=" + var2.size());
      ArrayList var19 = new ArrayList(var2.entrySet());
      Collections.sort(var19, new Comparator<Entry<String, List<String>>>() {
         public int compare(Entry<String, List<String>> var1, Entry<String, List<String>> var2) {
            return ((List)var2.getValue()).size() - ((List)var1.getValue()).size();
         }
      });
      int var20 = 0;

      for (Entry var23 : (Iterable<Entry>)(Iterable)var19) {
         if (var20++ >= 60) {
            break;
         }

         CBAgent.log(
            "AUDIT missing "
               + (String)var23.getKey()
               + "  (needed by "
               + ((List)var23.getValue()).size()
               + ", e.g. "
               + (String)((List)var23.getValue()).get(0)
               + ")"
         );
      }

      for (Entry var24 : (Iterable<Entry>)(Iterable)var3.entrySet()) {
         CBAgent.log("AUDIT other " + var24.getValue() + "x " + (String)var24.getKey());
      }

      CBAgent.log("AUDIT done");
   }
}
