package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.type.LabelElement;
import com.cheatbreaker.client.ui.element.type.ToggleElement;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public final class CullingSettings {
   public static final String ENTITY_NAME = "ENTITY CULLING";
   public static final String TILE_NAME = "TILE ENTITY CULLING";
   private static volatile boolean entityCulling;
   private static volatile boolean tileCulling;
   private static boolean loaded;
   private static Setting entitySetting;
   private static Setting tileSetting;

   private CullingSettings() {
   }

   public static void addRows(List var0, float var1) {
      var0.add(new LabelElement(OptimizationSettings.headerSetting("PERFORMANCE"), var1));
      var0.add(new LabelElement(OptimizationSettings.headerSetting("CULLING"), var1));
      var0.add(new ToggleElement(entitySetting(), var1));
      var0.add(new ToggleElement(tileSetting(), var1));
      CullingExtras.addRows(var0, var1);
      PerfTweaks.addRows(var0, var1);
      BetterFastRender.addRows(var0, var1);
   }

   public static synchronized Setting entitySetting() {
      if (entitySetting == null) {
         load();
         Setting var0 = new Setting("ENTITY CULLING");
         setValue(var0, entityCulling);
         var0.onChange(new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               CullingSettings.setEntityCulling(Boolean.TRUE.equals(var1));
            }
         });
         entitySetting = var0;
      }

      return entitySetting;
   }

   public static synchronized Setting tileSetting() {
      if (tileSetting == null) {
         load();
         Setting var0 = new Setting("TILE ENTITY CULLING");
         setValue(var0, tileCulling);
         var0.onChange(new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               CullingSettings.setTileCulling(Boolean.TRUE.equals(var1));
            }
         });
         tileSetting = var0;
      }

      return tileSetting;
   }

   public static boolean isEntityCulling() {
      return entityCulling;
   }

   public static boolean isTileCulling() {
      return tileCulling;
   }

   public static void setEntityCulling(boolean var0) {
      if (entityCulling != var0) {
         entityCulling = var0;
         save();
      }
   }

   public static void setTileCulling(boolean var0) {
      if (tileCulling != var0) {
         tileCulling = var0;
         save();
      }
   }

   private static void setValue(Setting var0, Object var1) {
      try {
         Field var2 = Setting.class.getDeclaredField("value");
         var2.setAccessible(true);
         var2.set(var0, var1);
      } catch (Throwable var3) {
         throw new RuntimeException(var3);
      }
   }

   private static File configFile() {
      return new File(new File("config", "client"), "culling.cfg");
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;
         File var0 = configFile();
         if (var0.isFile()) {
            try {
               FileInputStream var1 = new FileInputStream(var0);

               try {
                  Properties var2 = new Properties();
                  var2.load(var1);
                  entityCulling = Boolean.parseBoolean(var2.getProperty("entityCulling", "false"));
                  tileCulling = Boolean.parseBoolean(var2.getProperty("tileEntityCulling", "false"));
               } catch (Throwable var5) {
                  try {
                     var1.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }

                  throw var5;
               }

               var1.close();
            } catch (IOException var6) {
               System.err.println("[Culling] could not read " + var0 + ": " + var6);
            }
         }
      }
   }

   private static synchronized void save() {
      File var0 = configFile();

      try {
         File var1 = var0.getParentFile();
         if (var1 != null && !var1.isDirectory()) {
            var1.mkdirs();
         }

         Properties var2 = new Properties();
         var2.setProperty("entityCulling", Boolean.toString(entityCulling));
         var2.setProperty("tileEntityCulling", Boolean.toString(tileCulling));
         FileOutputStream var3 = new FileOutputStream(var0);

         try {
            var2.store(var3, "Culling settings");
         } catch (Throwable var7) {
            try {
               var3.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         var3.close();
      } catch (IOException var8) {
         System.err.println("[Culling] could not write " + var0 + ": " + var8);
      }
   }

   public static boolean keepEntity(boolean var0, Entity var1, Object var2, double var3, double var5, double var7, World var9) {
      CullingExtras.tick();
      if (var0 && entityCulling && var1 != null && var1 != var2 && var9 != null) {
         try {
            AxisAlignedBB var10 = var1.boundingBox;
            return var10 == null ? true : !isOccluded(var10, var3, var5 + 0.0, var7, var9);
         } catch (Throwable var11) {
            return true;
         }
      } else {
         return var0;
      }
   }

   public static boolean cullTile(AxisAlignedBB var0, double var1, double var3, double var5, World var7) {
      CullingExtras.tick();
      if (tileCulling && var0 != null && var7 != null) {
         try {
            return isOccluded(var0, var1, var3 + 0.0, var5, var7);
         } catch (Throwable var9) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isOccluded(AxisAlignedBB var0, double var1, double var3, double var5, World var7) {
      double var8 = var0.minX;
      double var10 = var0.minY;
      double var12 = var0.minZ;
      double var14 = var0.maxX;
      double var16 = var0.maxY;
      double var18 = var0.maxZ;
      double var20 = var14 - var8;
      double var22 = var16 - var10;
      double var24 = var18 - var12;
      if (!(var20 > 12.0) && !(var22 > 12.0) && !(var24 > 12.0) && !(var20 < 0.0) && !(var22 < 0.0) && !(var24 < 0.0)) {
         double var26 = (var8 + var14) * 0.5;
         double var28 = (var10 + var16) * 0.5;
         double var30 = (var12 + var18) * 0.5;
         double var32 = var26 - var1;
         double var34 = var28 - var3;
         double var36 = var30 - var5;
         double var38 = var32 * var32 + var34 * var34 + var36 * var36;
         if (!(var38 < 9.0) && !(var38 > 16384.0)) {
            double var40 = Math.min(0.05, var20 * 0.25);
            double var42 = Math.min(0.05, var22 * 0.25);
            double var44 = Math.min(0.05, var24 * 0.25);
            double var46 = var8 + var40;
            double var48 = var14 - var40;
            double var50 = var10 + var42;
            double var52 = var16 - var42;
            double var54 = var12 + var44;
            double var56 = var18 - var44;
            if (visible(var1, var3, var5, var26, var28, var30, var7)) {
               return false;
            } else if (visible(var1, var3, var5, var46, var50, var54, var7)) {
               return false;
            } else if (visible(var1, var3, var5, var48, var50, var54, var7)) {
               return false;
            } else if (visible(var1, var3, var5, var46, var52, var54, var7)) {
               return false;
            } else if (visible(var1, var3, var5, var48, var52, var54, var7)) {
               return false;
            } else if (visible(var1, var3, var5, var46, var50, var56, var7)) {
               return false;
            } else if (visible(var1, var3, var5, var48, var50, var56, var7)) {
               return false;
            } else if (visible(var1, var3, var5, var46, var52, var56, var7)) {
               return false;
            } else if (visible(var1, var3, var5, var48, var52, var56, var7)) {
               return false;
            } else {
               return visible(var1, var3, var5, var26, var52, var30, var7) ? false : !visible(var1, var3, var5, var26, var50, var30, var7);
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static int floor(double var0) {
      int var2 = (int)var0;
      return var0 < (double)var2 ? var2 - 1 : var2;
   }

   private static boolean visible(double var0, double var2, double var4, double var6, double var8, double var10, World var12) {
      int var13 = floor(var0);
      int var14 = floor(var2);
      int var15 = floor(var4);
      int var16 = floor(var6);
      int var17 = floor(var8);
      int var18 = floor(var10);
      double var19 = var6 - var0;
      double var21 = var8 - var2;
      double var23 = var10 - var4;
      int var25 = var19 > 0.0 ? 1 : -1;
      int var26 = var21 > 0.0 ? 1 : -1;
      int var27 = var23 > 0.0 ? 1 : -1;
      double var28 = Math.abs(var19);
      double var30 = Math.abs(var21);
      double var32 = Math.abs(var23);
      double var34 = var28 < 1.0E-9 ? Double.MAX_VALUE : 1.0 / var28;
      double var36 = var30 < 1.0E-9 ? Double.MAX_VALUE : 1.0 / var30;
      double var38 = var32 < 1.0E-9 ? Double.MAX_VALUE : 1.0 / var32;
      double var40 = var28 < 1.0E-9 ? Double.MAX_VALUE : (var19 > 0.0 ? (double)(var13 + 1) - var0 : var0 - (double)var13) * var34;
      double var42 = var30 < 1.0E-9 ? Double.MAX_VALUE : (var21 > 0.0 ? (double)(var14 + 1) - var2 : var2 - (double)var14) * var36;
      double var44 = var32 < 1.0E-9 ? Double.MAX_VALUE : (var23 > 0.0 ? (double)(var15 + 1) - var4 : var4 - (double)var15) * var38;

      for (int var46 = 0; var46 < 300; var46++) {
         if (var13 == var16 && var14 == var17 && var15 == var18) {
            return true;
         }

         if (var40 < var42) {
            if (var40 < var44) {
               if (var40 > 1.0) {
                  return true;
               }

               var13 += var25;
               var40 += var34;
            } else {
               if (var44 > 1.0) {
                  return true;
               }

               var15 += var27;
               var44 += var38;
            }
         } else if (var42 < var44) {
            if (var42 > 1.0) {
               return true;
            }

            var14 += var26;
            var42 += var36;
         } else {
            if (var44 > 1.0) {
               return true;
            }

            var15 += var27;
            var44 += var38;
         }

         if (var13 == var16 && var14 == var17 && var15 == var18) {
            return true;
         }

         if (var14 < 0 || var14 > 255) {
            return true;
         }

         Block var47 = var12.a_(var13, var14, var15);
         if (var47 != null && var47.isOpaqueCube()) {
            return false;
         }
      }

      return true;
   }

   static {
      load();
   }
}
