package com.cheatbreaker.client.ui.util;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderUtil {
   public static float field_792 = 0.0F;
   private static final double field_793 = 30.0;

   public static void method_496(float f, float f2, float f3, float f4, int n, int n2) {
      float var6 = 3.875F * 0.0010080645F;
      Tessellator var7 = Tessellator.instance;
      var7.startDrawingQuads();
      var7.addVertexWithUV((double)f, (double)(f2 + (float)n2), (double)field_792, (double)(f3 * var6), (double)((f4 + (float)n2) * var6));
      var7.addVertexWithUV(
         (double)(f + (float)n), (double)(f2 + (float)n2), (double)field_792, (double)((f3 + (float)n) * var6), (double)((f4 + (float)n2) * var6)
      );
      var7.addVertexWithUV((double)(f + (float)n), (double)f2, (double)field_792, (double)((f3 + (float)n) * var6), (double)(f4 * var6));
      var7.addVertexWithUV((double)f, (double)f2, (double)field_792, (double)(f3 * var6), (double)(f4 * var6));
      var7.draw();
   }

   public static void method_500(int n, int n2, int n3, int n4, ScaledResolution scaledResolution) {
      int var5 = scaledResolution.getScaleFactor();
      int var6 = n4 - n2;
      int var7 = n3 - n;
      int var8 = scaledResolution.getScaledHeight() - n4;
      GL11.glScissor(n * var5, var8 * var5, var7 * var5, var6 * var5);
   }

   public static void drawIcon(ResourceLocation resourceLocation, float f, float f2, float f3) {
      float var4 = f * 2.0F;
      float var5 = f * 2.0F;
      float var6 = 0.0F;
      float var7 = 0.0F;
      GL11.glEnable(3042);
      Minecraft.getMinecraft().renderEngine.bindTexture(resourceLocation);
      GL11.glBegin(7);
      GL11.glTexCoord2d((double)(var6 / f), (double)(var7 / f));
      GL11.glVertex2d((double)f2, (double)f3);
      GL11.glTexCoord2d((double)(var6 / f), (double)((var7 + f) / f));
      GL11.glVertex2d((double)f2, (double)(f3 + var5));
      GL11.glTexCoord2d((double)((var6 + f) / f), (double)((var7 + f) / f));
      GL11.glVertex2d((double)(f2 + var4), (double)(f3 + var5));
      GL11.glTexCoord2d((double)((var6 + f) / f), (double)(var7 / f));
      GL11.glVertex2d((double)(f2 + var4), (double)f3);
      GL11.glEnd();
      GL11.glDisable(3042);
   }

   public static void method_492(ResourceLocation resourceLocation, float f, float f2, float f3) {
      float var4 = f * 2.0F;
      float var5 = f * 2.0F;
      float var6 = 0.0F;
      float var7 = 0.0F;
      GL11.glEnable(3042);
      Minecraft.getMinecraft().getTextureManager().bindTexture(resourceLocation);
      GL11.glBegin(7);
      GL11.glTexCoord2d((double)(var6 / f), (double)(var7 / f));
      GL11.glVertex2d((double)f2, (double)f3);
      GL11.glTexCoord2d((double)(var6 / f), (double)((var7 + f) / f));
      GL11.glVertex2d((double)f2, (double)(f3 + var5));
      GL11.glTexCoord2d((double)((var6 + f) / f), (double)((var7 + f) / f));
      GL11.glVertex2d((double)(f2 + var4), (double)(f3 + var5));
      GL11.glTexCoord2d((double)((var6 + f) / f), (double)(var7 / f));
      GL11.glVertex2d((double)(f2 + var4), (double)f3);
      GL11.glEnd();
      GL11.glDisable(3042);
   }

   public static void method_501(ResourceLocation resourceLocation, float f, float f2, float f3, float f4) {
      float var5 = f3 / 2.0F;
      float var6 = 0.0F;
      float var7 = 0.0F;
      GL11.glEnable(3042);
      Minecraft.getMinecraft().renderEngine.bindTexture(resourceLocation);
      GL11.glBegin(7);
      GL11.glTexCoord2d((double)(var6 / var5), (double)(var7 / var5));
      GL11.glVertex2d((double)f, (double)f2);
      GL11.glTexCoord2d((double)(var6 / var5), (double)((var7 + var5) / var5));
      GL11.glVertex2d((double)f, (double)(f2 + f4));
      GL11.glTexCoord2d((double)((var6 + var5) / var5), (double)((var7 + var5) / var5));
      GL11.glVertex2d((double)(f + f3), (double)(f2 + f4));
      GL11.glTexCoord2d((double)((var6 + var5) / var5), (double)(var7 / var5));
      GL11.glVertex2d((double)(f + f3), (double)f2);
      GL11.glEnd();
      GL11.glDisable(3042);
   }

   public static void method_499(int x, int y, int width, int height, float f, int n5) {
      int var6 = height - y;
      int var7 = width - x;
      int var8 = n5 - height;
      GL11.glScissor((int)((float)x * f), (int)((float)var8 * f), (int)((float)var7 * f), (int)((float)var6 * f));
   }

   public static void method_494(double d, double d2, double d3, double d4, double d5, int n) {
      float var11 = (float)(n >> 24 & 0xFF) / (float)255;
      float var12 = (float)(n >> 16 & 0xFF) / (float)255;
      float var13 = (float)(n >> 8 & 0xFF) / (float)255;
      float var14 = (float)(n & 0xFF) / (float)255;
      GL11.glPushAttrib(0);
      GL11.glScaled(1.4761904F * 0.33870968393182915, 0.46794872796120124 * 1.0684931F, 1.0533333F * 0.47468356722498867);
      d *= (double)2;
      d2 *= (double)2;
      d3 *= (double)2;
      d4 *= (double)2;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glColor4f(var12, var13, var14, var11);
      GL11.glEnable(2848);
      GL11.glBegin(9);

      for (int var15 = 0; var15 <= 90; var15 += 3) {
         GL11.glVertex2d(
            d + d5 + Math.sin((double)var15 * 6.5973445528769465 * 0.47619048F / (double)180) * d5 * (double)-1,
            d2 + d5 + Math.cos((double)var15 * 42.5 * 0.07391982714328925 / (double)180) * d5 * (double)-1
         );
      }

      for (int var20 = 90; var20 <= 180; var20 += 3) {
         GL11.glVertex2d(
            d + d5 + Math.sin((double)var20 * (Math.PI * 2.0 / 11.0) * 5.5 / (double)180) * d5 * (double)-1,
            d4 - d5 + Math.cos((double)var20 * 0.21052632F * 14.922564993369743 / (double)180) * d5 * (double)-1
         );
      }

      for (int var21 = 0; var21 <= 90; var21 += 3) {
         GL11.glVertex2d(
            d3 - d5 + Math.sin((double)var21 * 4.466951941998311 * 0.7032967F / (double)180) * d5,
            d4 - d5 + Math.cos((double)var21 * 28.333334F * 0.11087973822685955 / (double)180) * d5
         );
      }

      for (int var22 = 90; var22 <= 180; var22 += 3) {
         GL11.glVertex2d(
            d3 - d5 + Math.sin((double)var22 * 0.6F * 5.2359875479235365 / (double)180) * d5,
            d2 + d5 + Math.cos((double)var22 * 2.8529413F * 1.1011767685204017 / (double)180) * d5
         );
      }

      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glScaled((double)2, (double)2, (double)2);
      GL11.glPopAttrib();
   }

   public static void method_493(double d, double d2, double d3) {
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      HudCache.glBlendFunc(770, 771);
      Tessellator var6 = Tessellator.instance;
      var6.startDrawing(6);
      var6.addVertex(d, d2, (double)field_792);
      double var7 = 3.0 * (Math.PI * 2.0 / 3.0);
      double var9 = var7 / (double)30;

      for (double var11 = -var9; var11 < var7; var11 += var9) {
         var6.addVertex(d + d3 * Math.cos(-var11), d2 + d3 * Math.sin(-var11), (double)field_792);
      }

      var6.draw();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
   }

   public static void method_495(double d, double d2, double d3, double d4, double d5, int n, double d6) {
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      d5 = (d5 + (double)n) % (double)n;
      Tessellator var13 = Tessellator.instance;

      for (double var14 = (double)360 / (double)n * d5; var14 < (double)360 / (double)n * (d5 + d6); var14++) {
         double var16 = var14 * 0.6976744F * 4.502949631183398 / (double)180;
         double var18 = (var14 - 1.0) * 1.9384295391612096 * 1.6206896F / (double)180;
         double[] var20 = new double[]{Math.cos(var16) * d3, -Math.sin(var16) * d3, Math.cos(var18) * d3, -Math.sin(var18) * d3};
         double[] var21 = new double[]{Math.cos(var16) * d4, -Math.sin(var16) * d4, Math.cos(var18) * d4, -Math.sin(var18) * d4};
         var13.startDrawing(7);
         var13.addVertex(d + var21[0], d2 + var21[1], 0.0);
         var13.addVertex(d + var21[2], d2 + var21[3], 0.0);
         var13.addVertex(d + var20[2], d2 + var20[3], 0.0);
         var13.addVertex(d + var20[0], d2 + var20[1], 0.0);
         var13.draw();
      }

      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
   }

   public static void method_498(float f, float f2, float f3, int n) {
      if (f2 < f) {
         float var4 = f;
         f = f2;
         f2 = var4;
      }

      Gui.drawRect(f, f3, f2 + 1.0F, f3 + 1.0F, n);
   }

   public static void method_491(float f, float f2, float f3, int n) {
      if (f3 < f2) {
         float var4 = f2;
         f2 = f3;
         f3 = var4;
      }

      Gui.drawRect(f, f2 + 1.0F, f + 1.0F, f3, n);
   }

   public static void method_490(float f, float f2, float f3, float f4, int n, int n2) {
      f *= 2.0F;
      f2 *= 2.0F;
      f3 *= 2.0F;
      f4 *= 2.0F;
      GL11.glScalef(0.53571427F * 0.93333334F, 0.6883117F * 0.7264151F, 0.28125F * 1.7777778F);
      Gui.drawRect(f + 1.0F, f2 + 1.0F, f3 - 1.0F, f4 - 1.0F, n2);
      method_491(f, f2 + 1.0F, f4 - 2.0F, n);
      method_491(f3 - 1.0F, f2 + 1.0F, f4 - 2.0F, n);
      method_498(f + 2.0F, f3 - (float)3, f2, n);
      method_498(f + 2.0F, f3 - (float)3, f4 - 1.0F, n);
      method_498(f + 1.0F, f + 1.0F, f2 + 1.0F, n);
      method_498(f3 - 2.0F, f3 - 2.0F, f2 + 1.0F, n);
      method_498(f3 - 2.0F, f3 - 2.0F, f4 - 2.0F, n);
      method_498(f + 1.0F, f + 1.0F, f4 - 2.0F, n);
      GL11.glScalef(2.0F, 2.0F, 2.0F);
   }

   public static void method_497(float f, float f2, float f3, float f4, int n, int n2, int n3) {
      f *= 2.0F;
      f2 *= 2.0F;
      f3 *= 2.0F;
      f4 *= 2.0F;
      GL11.glScalef(0.234375F * 2.1333334F, 0.65F * 0.7692308F, 0.5692308F * 0.87837833F);
      Gui.drawGradientRect(f + 1.0F, f2 + 1.0F, f3 - 1.0F, f4 - 1.0F, n2, n3);
      method_491(f, f2 + 1.0F, f4 - 2.0F, n);
      method_491(f3 - 1.0F, f2 + 1.0F, f4 - 2.0F, n);
      method_498(f + 2.0F, f3 - (float)3, f2, n);
      method_498(f + 2.0F, f3 - (float)3, f4 - 1.0F, n);
      method_498(f + 1.0F, f + 1.0F, f2 + 1.0F, n);
      method_498(f3 - 2.0F, f3 - 2.0F, f2 + 1.0F, n);
      method_498(f3 - 2.0F, f3 - 2.0F, f4 - 2.0F, n);
      method_498(f + 1.0F, f + 1.0F, f4 - 2.0F, n);
      GL11.glScalef(2.0F, 2.0F, 2.0F);
   }
}
