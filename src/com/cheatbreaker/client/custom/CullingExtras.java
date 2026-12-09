package com.cheatbreaker.client.custom;

import cbloader.CullingPrefs;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.type.ToggleElement;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Consumer;

public final class CullingExtras {
   public static final String GPU_NAME = "GPU CHUNK CULLING";
   public static final String FACE_NAME = "FACE CULL (RESTART)";
   public static final String PARTICLE_NAME = "PARTICLE CULLING";
   private static volatile boolean applied;
   private static Setting gpuSetting;
   private static Setting faceSetting;
   private static Setting particleSetting;

   private CullingExtras() {
   }

   public static void addRows(List var0, float var1) {
      try {
         var0.add(new ToggleElement(gpuSetting(), var1));
         var0.add(new ToggleElement(faceSetting(), var1));
         var0.add(new ToggleElement(particleSetting(), var1));
      } catch (Throwable var3) {
         CullingPrefs.log("could not add culling rows: " + var3);
      }
   }

   public static synchronized Setting gpuSetting() {
      if (gpuSetting == null) {
         Setting var0 = new Setting("GPU CHUNK CULLING");
         setValue(var0, CullingPrefs.get("gpuChunkCulling"));
         var0.onChange(new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               CullingExtras.onGpu(Boolean.TRUE.equals(var1));
            }
         });
         gpuSetting = var0;
      }

      return gpuSetting;
   }

   public static synchronized Setting faceSetting() {
      if (faceSetting == null) {
         Setting var0 = new Setting("FACE CULL (RESTART)");
         setValue(var0, CullingPrefs.get("faceCulling"));
         var0.onChange(new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               CullingExtras.onFace(Boolean.TRUE.equals(var1));
            }
         });
         faceSetting = var0;
      }

      return faceSetting;
   }

   public static synchronized Setting particleSetting() {
      if (particleSetting == null) {
         Setting var0 = new Setting("PARTICLE CULLING");
         setValue(var0, CullingPrefs.get("particleCulling"));
         var0.onChange(new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               CullingExtras.onParticle(Boolean.TRUE.equals(var1));
            }
         });
         particleSetting = var0;
      }

      return particleSetting;
   }

   public static void onGpu(boolean var0) {
      String var1 = applyGpu(var0);
      if (var0 && var1 != null && var1.startsWith("CPU_ONLY")) {
         var0 = false;
         if (gpuSetting != null) {
            setValue(gpuSetting, Boolean.FALSE);
         }
      }

      CullingPrefs.set("gpuChunkCulling", var0);
      CullingPrefs.log("GPU chunk culling -> " + (var0 ? "ON" : "OFF") + ": " + var1);
   }

   public static void onFace(boolean var0) {
      CullingPrefs.set("faceCulling", var0);
      CullingPrefs.log("face culling -> " + (var0 ? "ON" : "OFF") + " (takes effect after restart)");
   }

   public static void onParticle(boolean var0) {
      String var1 = applyParticle(var0);
      CullingPrefs.set("particleCulling", var0);
      CullingPrefs.log("particle culling -> " + (var0 ? "ON" : "OFF") + ": " + var1);
   }

   public static void tick() {
      if (!applied) {
         synchronized (CullingExtras.class) {
            if (applied) {
               return;
            }

            applied = true;
         }

         boolean var4 = CullingPrefs.get("gpuChunkCulling");
         String var1 = applyGpu(var4);
         if (var4 && var1 != null && var1.startsWith("CPU_ONLY")) {
            CullingPrefs.set("gpuChunkCulling", false);
            if (gpuSetting != null) {
               setValue(gpuSetting, Boolean.FALSE);
            }
         }

         CullingPrefs.log("startup: GPU chunk culling pref=" + var4 + " -> " + var1);
         boolean var2 = CullingPrefs.get("particleCulling");
         CullingPrefs.log("startup: particle culling pref=" + var2 + " -> " + applyParticle(var2));
      }
   }

   private static String applyGpu(boolean var0) {
      try {
         return CullingAngelica.setGpu(var0);
      } catch (Throwable var2) {
         return "not applied (" + var2 + ")";
      }
   }

   private static String applyParticle(boolean var0) {
      try {
         return CullingAngelica.setParticle(var0);
      } catch (Throwable var2) {
         return "not applied (" + var2 + ")";
      }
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
}
