package com.cheatbreaker.client.custom;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.main.Main;

public class AssetFix {
   private static final String INDEX = "1.7.10";

   public static void main(String[] var0) throws Exception {
      try {
         String var1 = null;
         String var2 = "1.7.10";

         for (int var3 = 0; var3 + 1 < var0.length; var3++) {
            if ("--assetsDir".equals(var0[var3])) {
               var1 = var0[var3 + 1];
            } else if ("--assetIndex".equals(var0[var3])) {
               var2 = var0[var3 + 1];
            }
         }

         if (var1 != null) {
            ensure(new File(var1), var2);
         }
      } catch (Throwable var4) {
         System.out.println("[Yuki] Sound check failed, continuing: " + var4);
      }

      Main.main(var0);
   }

   public static void ensure(File var0, String var1) throws Exception {
      File var2 = new File(var0, "indexes/" + var1 + ".json");
      if (!var2.isFile() || var2.length() < 1000L) {
         InputStream var3 = AssetFix.class.getResourceAsStream("/assets/indexes/" + var1 + ".json");
         if (var3 == null) {
            System.out.println("[Yuki] No asset index available, skipping sound check");
            return;
         }

         var2.getParentFile().mkdirs();
         copy(var3, var2);
      }

      String var14 = new String(readAll(new FileInputStream(var2)), "UTF-8");
      Matcher var4 = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\{\\s*\"hash\"\\s*:\\s*\"([0-9a-f]{40})\"\\s*,\\s*\"size\"\\s*:\\s*(\\d+)").matcher(var14);
      ArrayList var5 = new ArrayList();

      while (var4.find()) {
         String var6 = var4.group(1);
         if (var6.startsWith("minecraft/sounds")) {
            String var7 = var4.group(2);
            long var8 = Long.parseLong(var4.group(3));
            File var10 = new File(var0, "objects/" + var7.substring(0, 2) + "/" + var7);
            if (!var10.isFile() || var10.length() != var8) {
               var5.add(new String[]{var7, String.valueOf(var8)});
            }
         }
      }

      if (!var5.isEmpty()) {
         final String var15 = System.getProperty("cb.assets.url", "https://resources.download.minecraft.net/");
         final File var16 = new File(var0, "objects");
         final int var17 = var5.size();
         final AtomicInteger var9 = new AtomicInteger();
         final AtomicInteger var18 = new AtomicInteger();
         System.out.println("[Yuki] Downloading " + var17 + " missing sound files (first launch only)...");
         ExecutorService var11 = Executors.newFixedThreadPool(12);

         for (final String[] var13 : (Iterable<String[]>)(Iterable)var5) {
            var11.submit(new Runnable() {
               @Override
               public void run() {
                  boolean var1 = false;

                  for (int var2 = 0; var2 < 3 && !var1; var2++) {
                     try {
                        String var3 = var13[0];
                        File var4 = new File(var16, var3.substring(0, 2) + "/" + var3);
                        var4.getParentFile().mkdirs();
                        File var5 = new File(var4.getPath() + ".part");
                        HttpURLConnection var6 = (HttpURLConnection)new URL(var15 + var3.substring(0, 2) + "/" + var3).openConnection();
                        var6.setConnectTimeout(10000);
                        var6.setReadTimeout(20000);
                        AssetFix.copy(var6.getInputStream(), var5);
                        if (var5.length() == Long.parseLong(var13[1])) {
                           if (var4.exists()) {
                              var4.delete();
                           }

                           var1 = var5.renameTo(var4);
                        } else {
                           var5.delete();
                        }
                     } catch (Exception var7) {
                     }
                  }

                  if (!var1) {
                     var18.incrementAndGet();
                  }

                  int var8 = var9.incrementAndGet();
                  if (var8 % 100 == 0 || var8 == var17) {
                     System.out.println("[Yuki] Sounds: " + var8 + "/" + var17);
                  }
               }
            });
         }

         var11.shutdown();
         var11.awaitTermination(30L, TimeUnit.MINUTES);
         if (var18.get() > 0) {
            System.out.println("[Yuki] " + var18.get() + " sound files could not be downloaded (offline?). They'll be retried next launch.");
         }
      }
   }

   public static byte[] readAll(InputStream var0) throws IOException {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      byte[] var2 = new byte[16384];

      int var3;
      while ((var3 = var0.read(var2)) > 0) {
         var1.write(var2, 0, var3);
      }

      var0.close();
      return var1.toByteArray();
   }

   public static void copy(InputStream var0, File var1) throws IOException {
      FileOutputStream var2 = new FileOutputStream(var1);

      try {
         byte[] var3 = new byte[16384];

         int var4;
         while ((var4 = var0.read(var3)) > 0) {
            var2.write(var3, 0, var4);
         }
      } finally {
         var2.close();
         var0.close();
      }
   }
}
