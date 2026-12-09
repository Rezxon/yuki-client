package com.cheatbreaker.client.custom;

import cbloader.CullingPrefs;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.type.LabelElement;
import com.cheatbreaker.client.ui.element.type.ToggleElement;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;

/**
 * Extra render-side optimisations exposed in the optimisation settings menu.
 * Every flag is only consulted when its toggle is on, so vanilla behaviour is untouched by default.
 */
public final class PerfTweaks {
   public static final String FAST_CHEST_NAME = "FAST CHEST";
   public static final String LEAVES_NAME = "LEAVES CULLING";
   public static final String ARMOR_NAME = "ARMOR CULLING";
   public static final String ITEM_NAME = "ITEM CULLING";
   public static final String NAMETAG_NAME = "NAMETAG CULLING";
   public static final String CLOUD_NAME = "CLOUD CULLING";
   public static final String WEATHER_NAME = "WEATHER CULLING";
   public static final String SHADOW_NAME = "HIDE SHADOWS";
   public static final String FIRE_NAME = "HIDE ENTITY FIRE";

   private static final double CHEST_DISTANCE = 32.0;
   private static final double ARMOR_DISTANCE = 24.0;
   private static final double ITEM_DISTANCE = 24.0;
   private static final double NAMETAG_DISTANCE = 32.0;

   private static volatile boolean fastChest;
   private static volatile boolean leavesCulling;
   private static volatile boolean armorCulling;
   private static volatile boolean itemCulling;
   private static volatile boolean nametagCulling;
   private static volatile boolean cloudCulling;
   private static volatile boolean weatherCulling;
   private static volatile boolean hideEntityShadows;
   private static volatile boolean hideEntityFire;

   private static Setting fastSetting;
   private static Setting leavesSetting;
   private static Setting armorSetting;
   private static Setting itemSetting;
   private static Setting nametagSetting;
   private static Setting cloudSetting;
   private static Setting weatherSetting;
   private static Setting shadowSetting;
   private static Setting fireSetting;

   private PerfTweaks() {
   }

   static {
      fastChest = CullingPrefs.get("fastChest");
      leavesCulling = CullingPrefs.get("leavesCulling");
      armorCulling = CullingPrefs.get("armorCulling");
      itemCulling = CullingPrefs.get("itemCulling");
      nametagCulling = CullingPrefs.get("nametagCulling");
      cloudCulling = CullingPrefs.get("cloudCulling");
      weatherCulling = CullingPrefs.get("weatherCulling");
      hideEntityShadows = CullingPrefs.get("hideEntityShadows");
      hideEntityFire = CullingPrefs.get("hideEntityFire");
   }

   public static void addRows(List var0, float var1) {
      try {
         var0.add(new LabelElement(OptimizationSettings.headerSetting("VISUAL CULLING"), var1));
         var0.add(new ToggleElement(fastSetting(), var1));
         var0.add(new ToggleElement(leavesSetting(), var1));
         var0.add(new ToggleElement(armorSetting(), var1));
         var0.add(new ToggleElement(itemSetting(), var1));
         var0.add(new ToggleElement(nametagSetting(), var1));
         var0.add(new ToggleElement(cloudSetting(), var1));
         var0.add(new ToggleElement(weatherSetting(), var1));
         var0.add(new ToggleElement(shadowSetting(), var1));
         var0.add(new ToggleElement(fireSetting(), var1));
      } catch (Throwable var3) {
         CullingPrefs.log("could not add performance rows: " + var3);
      }
   }

   public static synchronized Setting fastSetting() {
      if (fastSetting == null) {
         fastSetting = make(FAST_CHEST_NAME, "fastChest", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               fastChest = var1;
            }
         });
      }

      return fastSetting;
   }

   public static synchronized Setting leavesSetting() {
      if (leavesSetting == null) {
         leavesSetting = make(LEAVES_NAME, "leavesCulling", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               leavesCulling = var1;
               try {
                  net.minecraft.client.Minecraft.getMinecraft().renderGlobal.loadRenderers();
               } catch (Throwable var3) {
               }
            }
         });
      }

      return leavesSetting;
   }

   public static synchronized Setting armorSetting() {
      if (armorSetting == null) {
         armorSetting = make(ARMOR_NAME, "armorCulling", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               armorCulling = var1;
            }
         });
      }

      return armorSetting;
   }

   public static synchronized Setting itemSetting() {
      if (itemSetting == null) {
         itemSetting = make(ITEM_NAME, "itemCulling", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               itemCulling = var1;
            }
         });
      }

      return itemSetting;
   }

   public static synchronized Setting nametagSetting() {
      if (nametagSetting == null) {
         nametagSetting = make(NAMETAG_NAME, "nametagCulling", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               nametagCulling = var1;
            }
         });
      }

      return nametagSetting;
   }

   public static synchronized Setting cloudSetting() {
      if (cloudSetting == null) {
         cloudSetting = make(CLOUD_NAME, "cloudCulling", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               cloudCulling = var1;
            }
         });
      }

      return cloudSetting;
   }

   public static synchronized Setting weatherSetting() {
      if (weatherSetting == null) {
         weatherSetting = make(WEATHER_NAME, "weatherCulling", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               weatherCulling = var1;
            }
         });
      }

      return weatherSetting;
   }

   public static synchronized Setting shadowSetting() {
      if (shadowSetting == null) {
         shadowSetting = make(SHADOW_NAME, "hideEntityShadows", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               hideEntityShadows = var1;
            }
         });
      }

      return shadowSetting;
   }

   public static synchronized Setting fireSetting() {
      if (fireSetting == null) {
         fireSetting = make(FIRE_NAME, "hideEntityFire", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               hideEntityFire = var1;
            }
         });
      }

      return fireSetting;
   }

   private static Setting make(final String var0, final String var1, final Consumer<Boolean> var2) {
      Setting var3 = new Setting(var0);
      setValue(var3, CullingPrefs.get(var1));
      var3.onChange(new Consumer<Object>() {
         public void accept(Object var1x) {
            boolean var2x = Boolean.TRUE.equals(var1x);
            var2.accept(var2x);
            CullingPrefs.set(var1, var2x);
            CullingPrefs.log(var0 + " -> " + (var2x ? "ON" : "OFF"));
         }
      });
      return var3;
   }

   private static void setValue(Setting var0, Object var1) {
      try {
         Field var2 = Setting.class.getDeclaredField("value");
         var2.setAccessible(true);
         var2.set(var0, var1);
      } catch (Throwable var3) {
         CullingPrefs.log("could not set toggle value: " + var3);
      }
   }

   public static boolean isFastChest() {
      return fastChest;
   }

   public static boolean isLeavesCulling() {
      return leavesCulling;
   }

   public static boolean isArmorCulling() {
      return armorCulling;
   }

   public static boolean isItemCulling() {
      return itemCulling;
   }

   public static boolean isNametagCulling() {
      return nametagCulling;
   }

   public static boolean isCloudCulling() {
      return cloudCulling;
   }

   public static boolean isWeatherCulling() {
      return weatherCulling;
   }

   public static boolean isHideEntityShadows() {
      return hideEntityShadows;
   }

   public static boolean isHideEntityFire() {
      return hideEntityFire;
   }

   public static void setFastChest(boolean v) { fastChest = v; CullingPrefs.set("fastChest", v); syncSetting(fastSetting, v); }
   public static void setLeavesCulling(boolean v) { leavesCulling = v; CullingPrefs.set("leavesCulling", v); syncSetting(leavesSetting, v); }
   public static void setArmorCulling(boolean v) { armorCulling = v; CullingPrefs.set("armorCulling", v); syncSetting(armorSetting, v); }
   public static void setItemCulling(boolean v) { itemCulling = v; CullingPrefs.set("itemCulling", v); syncSetting(itemSetting, v); }
   public static void setNametagCulling(boolean v) { nametagCulling = v; CullingPrefs.set("nametagCulling", v); syncSetting(nametagSetting, v); }
   public static void setCloudCulling(boolean v) { cloudCulling = v; CullingPrefs.set("cloudCulling", v); syncSetting(cloudSetting, v); }
   public static void setWeatherCulling(boolean v) { weatherCulling = v; CullingPrefs.set("weatherCulling", v); syncSetting(weatherSetting, v); }
   public static void setHideEntityShadows(boolean v) { hideEntityShadows = v; CullingPrefs.set("hideEntityShadows", v); syncSetting(shadowSetting, v); }
   public static void setHideEntityFire(boolean v) { hideEntityFire = v; CullingPrefs.set("hideEntityFire", v); syncSetting(fireSetting, v); }
   private static void syncSetting(Setting s, boolean v) { try { if (s != null) setValue(s, Boolean.valueOf(v)); } catch (Throwable ignored) {} }

   /** Distance-culls chests/ender chests; the block itself is still rendered normally. */
   public static boolean cullTileEntity(TileEntity var0, double var1, double var3, double var5) {
      if (!fastChest || var0 == null) {
         return false;
      }

      if (var0 instanceof TileEntityChest || var0 instanceof TileEntityEnderChest) {
         double var7 = (double)var0.xCoord + 0.5 - var1;
         double var9 = (double)var0.yCoord + 0.5 - var3;
         double var11 = (double)var0.zCoord + 0.5 - var5;
         return var7 * var7 + var9 * var9 + var11 * var11 > CHEST_DISTANCE * CHEST_DISTANCE;
      }

      return false;
   }

   /** Skipped entity types are simply not drawn; they keep ticking and stay interactive. */
   public static boolean keepEntity(Entity var0, double var1, double var3, double var5) {
      if (!itemCulling || !(var0 instanceof EntityItem)) {
         return true;
      }

      double var7 = var0.posX - var1;
      double var9 = var0.posY - var3;
      double var11 = var0.posZ - var5;
      return var7 * var7 + var9 * var9 + var11 * var11 <= ITEM_DISTANCE * ITEM_DISTANCE;
   }

   public static boolean cullArmor(Entity var0) {
      if (!armorCulling || var0 == null) {
         return false;
      }

      double var1 = var0.posX - net.minecraft.client.renderer.entity.RenderManager.renderPosX;
      double var3 = var0.posY - net.minecraft.client.renderer.entity.RenderManager.renderPosY;
      double var5 = var0.posZ - net.minecraft.client.renderer.entity.RenderManager.renderPosZ;
      return var1 * var1 + var3 * var3 + var5 * var5 > ARMOR_DISTANCE * ARMOR_DISTANCE;
   }

   public static boolean cullNametag(double var0) {
      return nametagCulling && var0 > NAMETAG_DISTANCE * NAMETAG_DISTANCE;
   }
}
