package com.cheatbreaker.client.custom;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.input.Keyboard;

public class AutoTextStore {
   public static final List<AutoTextStore.Entry> entries = new ArrayList<>();
   public static final File FILE = new File("config", "autotext_hotkeys.cfg");
   public static boolean loaded;

   public static synchronized void load() {
      if (!loaded) {
         loaded = true;
         entries.clear();
         boolean var0 = FILE.exists();
         if (var0) {
            try {
               BufferedReader var1 = new BufferedReader(new InputStreamReader(new FileInputStream(FILE), "UTF-8"));

               String var2;
               while ((var2 = var1.readLine()) != null) {
                  int var3 = var2.indexOf(124);
                  if (var3 >= 0) {
                     AutoTextStore.Entry var4 = new AutoTextStore.Entry();
                     String var5 = var2.substring(0, var3).trim();
                     if (var5.length() > 0) {
                        String[] var6 = var5.split(",");
                        int[] var7 = new int[var6.length];

                        for (int var8 = 0; var8 < var6.length; var8++) {
                           var7[var8] = Integer.parseInt(var6[var8].trim());
                        }

                        var4.keys = var7;
                     }

                     var4.command = var2.substring(var3 + 1);
                     entries.add(var4);
                  }
               }

               var1.close();
            } catch (Throwable var9) {
               var9.printStackTrace();
            }
         }

         boolean var10;
         for (var10 = false; entries.size() < 3; var10 = true) {
            entries.add(new AutoTextStore.Entry());
         }

         if (!var0 || var10) {
            save();
         }
      }
   }

   public static synchronized void save() {
      try {
         File var0 = FILE.getAbsoluteFile().getParentFile();
         if (var0 != null) {
            var0.mkdirs();
         }

         PrintWriter var1 = new PrintWriter(new OutputStreamWriter(new FileOutputStream(FILE), "UTF-8"));

         for (AutoTextStore.Entry var3 : entries) {
            StringBuilder var4 = new StringBuilder();

            for (int var5 = 0; var5 < var3.keys.length; var5++) {
               if (var5 > 0) {
                  var4.append(',');
               }

               var4.append(var3.keys[var5]);
            }

            var1.println(var4 + "|" + var3.command.replace('\n', ' ').replace('\r', ' '));
         }

         var1.close();
      } catch (Throwable var6) {
         var6.printStackTrace();
      }
   }

   public static String keyName(int[] var0) {
      if (var0.length == 0) {
         return "NONE";
      } else {
         StringBuilder var1 = new StringBuilder();

         for (int var2 = 0; var2 < var0.length; var2++) {
            if (var2 > 0) {
               var1.append(" + ");
            }

            int var3 = var0[var2];
            String var4 = Keyboard.getKeyName(var3);
            if (var4 == null) {
               var4 = "KEY" + var3;
            }

            if (var3 == 29) {
               var4 = "LCTRL";
            } else if (var3 == 157) {
               var4 = "RCTRL";
            } else if (var3 == 56) {
               var4 = "LALT";
            } else if (var3 == 184) {
               var4 = "RALT";
            }

            var1.append(var4);
         }

         return var1.toString();
      }
   }

   public static class Entry {
      public String command = "";
      public int[] keys = new int[0];
      public boolean wasDown;
   }
}
