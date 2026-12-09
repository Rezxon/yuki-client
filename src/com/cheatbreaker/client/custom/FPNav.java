package com.cheatbreaker.client.custom;

import com.mcpacks.async.AsyncPackIndexer;
import com.mcpacks.async.AsyncPackIndexer.Hit;
import com.mcpacks.core.PackScanner;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiResourcePackAvailable;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.ResourcePackListEntryFound;
import net.minecraft.client.resources.ResourcePackRepository;

public final class FPNav {
   private static File currentFolder;
   private static File root;
   private static volatile boolean dirty;
   private static volatile File pendingTarget;
   private static volatile boolean pendingBack;
   private static volatile boolean pendingNav;
   private static GuiScreenResourcePacks lastScreen;
   private static GuiScreenResourcePacks lastSeen;
   private static final LinkedHashSet<ResourcePackListEntryFound> known = new LinkedHashSet<>();
   private static final Map<String, Integer> countCache = new HashMap<>();
   private static long countStamp;
   private static String status = "";
   private static Field fSearch;
   private static Field fRepoFile;
   private static Field fMaster;
   private static Field fWidget;

   private FPNav() {
   }

   public static void markDirty() {
      dirty = true;
   }

   public static void requestOpen(File var0, boolean var1) {
      pendingTarget = var0;
      pendingBack = var1;
      pendingNav = true;
   }

   private static void ensureRoot(GuiScreenResourcePacks var0) {
      File var1 = var0.mc.getResourcePackRepository().getDirResourcepacks();
      if (root == null || !root.equals(var1)) {
         root = var1;
         currentFolder = var1;
      }

      if (currentFolder == null || !currentFolder.isDirectory()) {
         currentFolder = root;
      }
   }

   private static String query(GuiScreenResourcePacks var0) {
      try {
         if (fSearch == null) {
            fSearch = GuiScreenResourcePacks.class.getDeclaredField("guiTextField");
            fSearch.setAccessible(true);
         }

         GuiTextField var1 = (GuiTextField)fSearch.get(var0);
         String var2 = var1.getText();
         return var2 == null ? "" : var2.trim();
      } catch (Throwable var3) {
         return "";
      }
   }

   private static List masterOf(GuiScreenResourcePacks var0) {
      try {
         if (fMaster == null) {
            fMaster = GuiScreenResourcePacks.class.getDeclaredField("list2");
            fMaster.setAccessible(true);
         }

         List var1 = (List)fMaster.get(var0);
         return (List)(var1 == null ? new ArrayList() : var1);
      } catch (Throwable var2) {
         return new ArrayList();
      }
   }

   private static File fileOf(ResourcePackListEntryFound var0) {
      try {
         ResourcePackRepository.Entry var1 = var0.func_148318_i();
         if (fRepoFile == null) {
            fRepoFile = ResourcePackRepository.Entry.class.getDeclaredField("resourcePackFile");
            fRepoFile.setAccessible(true);
         }

         return (File)fRepoFile.get(var1);
      } catch (Throwable var2) {
         return null;
      }
   }

   private static int countOf(File var0) {
      int var1 = AsyncPackIndexer.packCountForFolder(var0);
      return var1 >= 0 ? var1 : PackScanner.countRecursive(root, var0);
   }

   public static void tick(GuiScreenResourcePacks var0) {
      lastScreen = var0;
      if (var0 != lastSeen) {
         lastSeen = var0;
         known.clear();
         dirty = false;
         pendingNav = false;
         status = "";
      } else {
         if (pendingNav) {
            pendingNav = false;
            if (pendingBack) {
               File var1 = currentFolder == null ? null : currentFolder.getParentFile();
               if (var1 != null && root != null && PackScanner.layerOf(root, var1) >= 0) {
                  currentFolder = var1;
               }
            } else if (pendingTarget != null && pendingTarget.isDirectory()) {
               currentFolder = pendingTarget;
            }

            dirty = true;
         }

         if (dirty) {
            dirty = false;

            try {
               refresh(var0);
            } catch (Throwable var2) {
               var2.printStackTrace();
            }
         }
      }
   }

   private static void refresh(GuiScreenResourcePacks var0) {
      ensureRoot(var0);
      List var1 = var0.func_146964_g();
      List var2 = var0.func_146963_h();

      for (Object var5 : masterOf(var0)) {
         if (var5 instanceof ResourcePackListEntryFound) {
            FPDedupe.add(known, (ResourcePackListEntryFound)var5);
         }
      }

      for (Object var16 : new ArrayList(var1)) {
         if (var16 instanceof ResourcePackListEntryFound) {
            FPDedupe.add(known, (ResourcePackListEntryFound)var16);
         }
      }

      FPDedupe.removeAll(known, new HashSet(var2));
      ArrayList var15 = new ArrayList();
      String var17 = query(var0);
      if (!var17.isEmpty()) {
         long var6 = System.nanoTime();
         HashSet var8 = new HashSet();

         for (Hit var10 : AsyncPackIndexer.search(var17)) {
            var8.add(var10.file.getAbsolutePath());
         }

         ArrayList var23 = new ArrayList();

         for (ResourcePackListEntryFound var11 : known) {
            File var12 = fileOf(var11);
            if (var12 != null && var8.contains(var12.getAbsolutePath())) {
               var23.add(var11);
            }
         }

         if (!AsyncPackIndexer.isReady()) {
            String var26 = var17.toLowerCase();

            for (ResourcePackListEntryFound var30 : known) {
               if (var30.func_148312_b().toLowerCase().contains(var26) && !var23.contains(var30)) {
                  var23.add(var30);
               }
            }
         }

         var15.addAll(var23);
         double var27 = (double)(System.nanoTime() - var6) / 1000000.0;
         status = "Search: " + var23.size() + " result" + (var23.size() == 1 ? "" : "s") + " across all layers (" + String.format("%.2f", var27) + " ms)";
      } else {
         int var18 = PackScanner.layerOf(root, currentFolder);
         if (var18 > 0) {
            var15.add(new FPFolderEntry(var0, currentFolder.getParentFile(), true, var18 - 1, 0));
         }

         if (var18 < 3) {
            for (File var21 : PackScanner.listFolders(currentFolder)) {
               var15.add(new FPFolderEntry(var0, var21, false, var18 + 1, countOf(var21)));
            }
         }

         ArrayList var20 = new ArrayList();

         for (ResourcePackListEntryFound var24 : known) {
            File var28 = fileOf(var24);
            if (var28 != null && var28.getParentFile() != null && var28.getParentFile().equals(currentFolder)) {
               var20.add(var24);
            }
         }

         var15.addAll(var20);
         status = breadcrumb(var18);
      }

      var1.clear();
      var1.addAll(var15);

      try {
         if (fWidget == null) {
            fWidget = GuiScreenResourcePacks.class.getDeclaredField("field_146970_i");
            fWidget.setAccessible(true);
         }

         GuiResourcePackAvailable var19 = (GuiResourcePackAvailable)fWidget.get(var0);
         var19.field_148204_l = var1;
      } catch (Throwable var13) {
         var13.printStackTrace();
      }
   }

   private static String breadcrumb(int var0) {
      StringBuilder var1 = new StringBuilder("resourcepacks");
      if (var0 > 0) {
         String var2 = currentFolder.getAbsolutePath().substring(root.getAbsolutePath().length()).replace(File.separatorChar, '/');
         var1.append(var2.replace("/", " / "));
      }

      var1.append("   [Layer ").append(var0).append("/").append(3).append("]");
      return var1.toString();
   }

   public static void overlay() {
      GuiScreenResourcePacks var0 = lastScreen;
      if (var0 != null && !status.isEmpty()) {
         FontRenderer var1 = var0.fontRendererObj;
         int var2 = var1.getStringWidth(status);
         var1.drawStringWithShadow(status, (float)(var0.width / 2 - var2 / 2), 27.0F, 10526880);
      }
   }
}
