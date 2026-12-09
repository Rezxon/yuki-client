package cbloader;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Properties;

public final class CullingPrefs {
   public static final String GPU = "gpuChunkCulling";
   public static final String FACE = "faceCulling";
   public static final String PARTICLE = "particleCulling";
   private static final String FACE_CONFIG = "cbmixins/notfine_faceculling.json";
   private static Properties props;

   private CullingPrefs() {
   }

   private static File file() {
      return new File(new File("config", "client"), "culling-extras.cfg");
   }

   private static boolean defaultFor(String var0) {
      return !"gpuChunkCulling".equals(var0)
         && !"fastChest".equals(var0)
         && !"leavesCulling".equals(var0)
         && !"armorCulling".equals(var0)
         && !"itemCulling".equals(var0)
         && !"nametagCulling".equals(var0)
         && !"cloudCulling".equals(var0)
         && !"weatherCulling".equals(var0);
   }

   private static synchronized Properties props() {
      if (props == null) {
         props = new Properties();
         File var0 = file();
         if (var0.isFile()) {
            FileInputStream var1 = null;

            try {
               var1 = new FileInputStream(var0);
               props.load(var1);
            } catch (Throwable var11) {
               log("could not read " + var0 + ": " + var11);
            } finally {
               if (var1 != null) {
                  try {
                     var1.close();
                  } catch (Throwable var10) {
                  }
               }
            }
         }
      }

      return props;
   }

   public static synchronized boolean get(String var0) {
      String var1 = props().getProperty(var0);
      return var1 == null ? defaultFor(var0) : Boolean.parseBoolean(var1.trim());
   }

   public static synchronized void set(String var0, boolean var1) {
      Properties var2 = props();
      var2.setProperty(var0, Boolean.toString(var1));
      File var3 = file();
      FileOutputStream var4 = null;

      try {
         File var5 = var3.getParentFile();
         if (var5 != null && !var5.isDirectory()) {
            var5.mkdirs();
         }

         var4 = new FileOutputStream(var3);
         var2.store(var4, "Extra culling settings (true/false). faceCulling needs a game restart.");
      } catch (Throwable var14) {
         log("could not write " + var3 + ": " + var14);
      } finally {
         if (var4 != null) {
            try {
               var4.close();
            } catch (Throwable var13) {
            }
         }
      }
   }

   public static void log(String var0) {
      try {
         CBAgent.log("[Culling] " + var0);
      } catch (Throwable var2) {
         System.err.println("[Culling] " + var0);
      }
   }

   public static String[] adjustConfigs(String[] var0) {
      try {
         if (var0 == null) {
            return var0;
         } else {
            boolean var1 = get("faceCulling");
            boolean var2 = false;
            boolean var3 = false;
            ArrayList var4 = new ArrayList();

            for (String var8 : var0) {
               if (var8 != null && var8.trim().length() > 0) {
                  var2 = true;
               }

               if (var8 == null || !var8.contains("notfine_faceculling")) {
                  var4.add(var8);
               } else if (var1) {
                  var3 = true;
                  var4.add(var8);
               } else {
                  log("face culling OFF: skipping " + var8);
               }
            }

            if (var1 && !var3 && var2) {
               var4.add("cbmixins/notfine_faceculling.json");
               log("face culling ON: adding cbmixins/notfine_faceculling.json");
            } else if (var1 && var3) {
               log("face culling ON: cbmixins/notfine_faceculling.json already requested");
            } else if (var1 && !var2) {
               log("face culling ON, but no mixin configs are registered (mixin mode off); nothing added");
            }

            return (String[])var4.toArray(new String[0]);
         }
      } catch (Throwable var9) {
         log("adjustConfigs failed, using original list: " + var9);
         return var0;
      }
   }
}
