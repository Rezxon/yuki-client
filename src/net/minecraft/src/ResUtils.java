package net.minecraft.src;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.util.ResourceLocation;

public class ResUtils {
   public static String[] collectFiles(String prefix, String suffix) {
      return collectFiles(new String[]{prefix}, new String[]{suffix});
   }

   public static String[] collectFiles(String[] prefixes, String[] suffixes) {
      LinkedHashSet var2 = new LinkedHashSet();
      IResourcePack[] var3 = Config.getResourcePacks();

      for (int var4 = 0; var4 < var3.length; var4++) {
         IResourcePack var5 = var3[var4];
         String[] var6 = collectFiles(var5, prefixes, suffixes, (String[])null);
         var2.addAll(Arrays.asList(var6));
      }

      return (String[])var2.toArray(new String[var2.size()]);
   }

   public static String[] collectFiles(IResourcePack rp, String prefix, String suffix, String[] defaultPaths) {
      return collectFiles(rp, new String[]{prefix}, new String[]{suffix}, defaultPaths);
   }

   public static String[] collectFiles(IResourcePack rp, String[] prefixes, String[] suffixes) {
      return collectFiles(rp, prefixes, suffixes, (String[])null);
   }

   public static String[] collectFiles(IResourcePack rp, String[] prefixes, String[] suffixes, String[] defaultPaths) {
      if (rp instanceof DefaultResourcePack) {
         return collectFilesFixed(rp, defaultPaths);
      } else if (!(rp instanceof AbstractResourcePack)) {
         return new String[0];
      } else {
         AbstractResourcePack var4 = (AbstractResourcePack)rp;
         File var5 = ResourceUtils.getResourcePackFile(var4);
         return var5 == null
            ? new String[0]
            : (
               var5.isDirectory()
                  ? collectFilesFolder(var5, "", prefixes, suffixes)
                  : (var5.isFile() ? collectFilesZIP(var5, prefixes, suffixes) : new String[0])
            );
      }
   }

   private static String[] collectFilesFixed(IResourcePack rp, String[] paths) {
      if (paths == null) {
         return new String[0];
      } else {
         ArrayList var2 = new ArrayList();

         for (int var3 = 0; var3 < paths.length; var3++) {
            String var4 = paths[var3];
            ResourceLocation var5 = new ResourceLocation(var4);
            if (rp.resourceExists(var5)) {
               var2.add(var4);
            }
         }

         return (String[])var2.toArray(new String[var2.size()]);
      }
   }

   private static String[] collectFilesFolder(File tpFile, String basePath, String[] prefixes, String[] suffixes) {
      ArrayList var4 = new ArrayList();
      String var5 = "assets/minecraft/";
      File[] var6 = tpFile.listFiles();
      if (var6 == null) {
         return new String[0];
      } else {
         for (int var7 = 0; var7 < var6.length; var7++) {
            File var8 = var6[var7];
            if (var8.isFile()) {
               String var13 = basePath + var8.getName();
               if (var13.startsWith(var5)) {
                  var13 = var13.substring(var5.length());
                  if (StrUtils.startsWith(var13, prefixes) && StrUtils.endsWith(var13, suffixes)) {
                     var4.add(var13);
                  }
               }
            } else if (var8.isDirectory()) {
               String var9 = basePath + var8.getName() + "/";
               String[] var10 = collectFilesFolder(var8, var9, prefixes, suffixes);

               for (int var11 = 0; var11 < var10.length; var11++) {
                  String var12 = var10[var11];
                  var4.add(var12);
               }
            }
         }

         return (String[])var4.toArray(new String[var4.size()]);
      }
   }

   private static String[] collectFilesZIP(File tpFile, String[] prefixes, String[] suffixes) {
      ArrayList var3 = new ArrayList();
      String var4 = "assets/minecraft/";

      try {
         ZipFile var5 = new ZipFile(tpFile);
         Enumeration var6 = var5.entries();

         while (var6.hasMoreElements()) {
            ZipEntry var7 = (ZipEntry)var6.nextElement();
            String var8 = var7.getName();
            if (var8.startsWith(var4)) {
               var8 = var8.substring(var4.length());
               if (StrUtils.startsWith(var8, prefixes) && StrUtils.endsWith(var8, suffixes)) {
                  var3.add(var8);
               }
            }
         }

         var5.close();
         return (String[])var3.toArray(new String[var3.size()]);
      } catch (IOException var9) {
         var9.printStackTrace();
         return new String[0];
      }
   }
}
