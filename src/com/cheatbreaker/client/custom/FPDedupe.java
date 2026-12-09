package com.cheatbreaker.client.custom;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import net.minecraft.client.resources.ResourcePackListEntryFound;
import net.minecraft.client.resources.ResourcePackRepository;

public class FPDedupe {
   private static Field repoFile;
   private static final Map<Object, String> cache = new IdentityHashMap<>();

   private static synchronized String pathOf(Object var0) {
      if (!(var0 instanceof ResourcePackListEntryFound)) {
         return null;
      } else {
         String var1 = cache.get(var0);
         if (var1 != null) {
            return var1.isEmpty() ? null : var1;
         } else {
            String var2 = "";

            try {
               ResourcePackRepository.Entry var3 = ((ResourcePackListEntryFound)var0).func_148318_i();
               if (var3 != null) {
                  if (repoFile == null) {
                     repoFile = ResourcePackRepository.Entry.class.getDeclaredField("resourcePackFile");
                     repoFile.setAccessible(true);
                  }

                  Object var4 = repoFile.get(var3);
                  if (var4 instanceof File) {
                     var2 = ((File)var4).getAbsolutePath();
                  }
               }
            } catch (Throwable var5) {
            }

            if (cache.size() > 50000) {
               cache.clear();
            }

            cache.put(var0, var2);
            return var2.isEmpty() ? null : var2;
         }
      }
   }

   public static boolean add(LinkedHashSet var0, Object var1) {
      String var2 = pathOf(var1);
      if (var2 != null) {
         ArrayList var3 = null;
         int var4 = 0;

         for (Object var6 : var0) {
            if (var6 == var1) {
               return false;
            }

            if (var2.equals(pathOf(var6))) {
               var3 = new ArrayList(var0);
               var3.set(var4, var1);
               break;
            }

            var4++;
         }

         if (var3 != null) {
            var0.clear();
            var0.addAll(var3);
            return true;
         }
      }

      return var0.add(var1);
   }

   public static boolean removeAll(LinkedHashSet var0, Collection var1) {
      HashSet var2 = new HashSet();

      for (Object var4 : var1) {
         String var5 = pathOf(var4);
         if (var5 != null) {
            var2.add(var5);
         }
      }

      boolean var6 = var0.removeAll(var1);
      Iterator var7 = var0.iterator();

      while (var7.hasNext()) {
         String var8 = pathOf(var7.next());
         if (var8 != null && var2.contains(var8)) {
            var7.remove();
            var6 = true;
         }
      }

      return var6;
   }
}
