package com.cheatbreaker.client.custom;

import org.lwjgl.opengl.GL11;

/**
 * Tiny per-section GL state cache. Entries start "unknown", so the first call always reaches the
 * driver and the cache can never skip a state change that happened outside the guarded section.
 * Call {@link #invalidate()} before and after a guarded block.
 */
public final class GlStateCache {
   private static boolean enabled = true;
   private static boolean blendKnown;
   private static boolean blendOn;
   private static boolean depthMaskKnown;
   private static boolean depthMask;
   private static boolean alphaKnown;
   private static boolean alphaOn;
   private static boolean blendFuncKnown;
   private static int blendSrc;
   private static int blendDst;
   private static boolean alphaFuncKnown;
   private static int alphaFunc;
   private static float alphaRef;

   private GlStateCache() {
   }

   public static void setEnabled(boolean var0) {
      enabled = var0;
      invalidate();
   }

   public static void invalidate() {
      blendKnown = false;
      depthMaskKnown = false;
      alphaKnown = false;
      blendFuncKnown = false;
      alphaFuncKnown = false;
   }

   public static void enable(int var0) {
      if (!enabled) {
         GL11.glEnable(var0);
      } else if (var0 == 3042) {
         if (!blendKnown || !blendOn) {
            GL11.glEnable(var0);
            blendKnown = true;
            blendOn = true;
         }
      } else if (var0 == 3008) {
         if (!alphaKnown || !alphaOn) {
            GL11.glEnable(var0);
            alphaKnown = true;
            alphaOn = true;
         }
      } else {
         GL11.glEnable(var0);
      }
   }

   public static void disable(int var0) {
      if (!enabled) {
         GL11.glDisable(var0);
      } else if (var0 == 3042) {
         if (!blendKnown || blendOn) {
            GL11.glDisable(var0);
            blendKnown = true;
            blendOn = false;
         }
      } else if (var0 == 3008) {
         if (!alphaKnown || alphaOn) {
            GL11.glDisable(var0);
            alphaKnown = true;
            alphaOn = false;
         }
      } else {
         GL11.glDisable(var0);
      }
   }

   public static void depthMask(boolean var0) {
      if (!enabled) {
         GL11.glDepthMask(var0);
      } else if (!depthMaskKnown || depthMask != var0) {
         GL11.glDepthMask(var0);
         depthMaskKnown = true;
         depthMask = var0;
      }
   }

   public static void blendFunc(int var0, int var1) {
      if (!enabled) {
         GL11.glBlendFunc(var0, var1);
      } else if (!blendFuncKnown || blendSrc != var0 || blendDst != var1) {
         GL11.glBlendFunc(var0, var1);
         blendFuncKnown = true;
         blendSrc = var0;
         blendDst = var1;
      }
   }

   public static void alphaFunc(int var0, float var1) {
      if (!enabled) {
         GL11.glAlphaFunc(var0, var1);
      } else if (!alphaFuncKnown || alphaFunc != var0 || alphaRef != var1) {
         GL11.glAlphaFunc(var0, var1);
         alphaFuncKnown = true;
         alphaFunc = var0;
         alphaRef = var1;
      }
   }
}
