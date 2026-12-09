package net.minecraft.client.gui;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class Gui {
   public static final ResourceLocation optionsBackground = new ResourceLocation("textures/gui/options_background.png");
   public static final ResourceLocation statIcons = new ResourceLocation("textures/gui/container/stats_icons.png");
   public static final ResourceLocation icons = new ResourceLocation("textures/gui/icons.png");
   public static float zLevel;

   public void drawHorizontalLine(int startX, int endX, int y, int color) {
      if (endX < startX) {
         int var5 = startX;
         startX = endX;
         endX = var5;
      }

      drawRect((float)startX, (float)y, (float)(endX + 1), (float)(y + 1), color);
   }

   public void drawVerticalLine(int x, int startY, int endY, int color) {
      if (endY < startY) {
         int var5 = startY;
         startY = endY;
         endY = var5;
      }

      drawRect((float)x, (float)(startY + 1), (float)(x + 1), (float)endY, color);
   }

   public static void drawRectWithOutline(float f, float f2, float f3, float f4, float f5, int n, int n2) {
      drawRect(f + f5, f2 + f5, f3 - f5, f4 - f5, n2);
      drawRect(f, f2 + f5, f + f5, f4 - f5, n);
      drawRect(f3 - f5, f2 + f5, f3, f4 - f5, n);
      drawRect(f, f2, f3, f2 + f5, n);
      drawRect(f, f4 - f5, f3, f4, n);
   }

   public static void drawBoxWithOutLine(float f, float f2, float f3, float f4, float f5, int n, int n2) {
      drawRect(f, f2, f3, f4, n2);
      drawRect(f - f5, f2 - f5, f, f4 + f5, n);
      drawRect(f3, f2 - f5, f3 + f5, f4 + f5, n);
      drawRect(f, f2 - f5, f3, f2, n);
      drawRect(f, f4, f3, f4 + f5, n);
   }

   public static void drawRect(float par1, float par2, float par3, float par4, int par5) {
      if (par1 < par3) {
         float var5 = par1;
         par1 = par3;
         par3 = var5;
      }

      if (par2 < par4) {
         float var11 = par2;
         par2 = par4;
         par4 = var11;
      }

      float var6 = (float)(par5 >> 24 & 0xFF) / 255.0F;
      float var7 = (float)(par5 >> 16 & 0xFF) / 255.0F;
      float var8 = (float)(par5 >> 8 & 0xFF) / 255.0F;
      float var9 = (float)(par5 & 0xFF) / 255.0F;
      Tessellator var10 = Tessellator.instance;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(var7, var8, var9, var6);
      var10.startDrawingQuads();
      var10.addVertex((double)par1, (double)par4, 0.0);
      var10.addVertex((double)par3, (double)par4, 0.0);
      var10.addVertex((double)par3, (double)par2, 0.0);
      var10.addVertex((double)par1, (double)par2, 0.0);
      var10.draw();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
   }

   public static void drawGradientRect(float par1, float par2, float par3, float par4, int par5, int par6) {
      float var6 = (float)(par5 >> 24 & 0xFF) / 255.0F;
      float var7 = (float)(par5 >> 16 & 0xFF) / 255.0F;
      float var8 = (float)(par5 >> 8 & 0xFF) / 255.0F;
      float var9 = (float)(par5 & 0xFF) / 255.0F;
      float var10 = (float)(par6 >> 24 & 0xFF) / 255.0F;
      float var11 = (float)(par6 >> 16 & 0xFF) / 255.0F;
      float var12 = (float)(par6 >> 8 & 0xFF) / 255.0F;
      float var13 = (float)(par6 & 0xFF) / 255.0F;
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glShadeModel(7425);
      Tessellator var14 = Tessellator.instance;
      var14.startDrawingQuads();
      var14.setColorRGBA_F(var7, var8, var9, var6);
      var14.addVertex((double)par3, (double)par2, (double)zLevel);
      var14.addVertex((double)par1, (double)par2, (double)zLevel);
      var14.setColorRGBA_F(var11, var12, var13, var10);
      var14.addVertex((double)par1, (double)par4, (double)zLevel);
      var14.addVertex((double)par3, (double)par4, (double)zLevel);
      var14.draw();
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(3553);
   }

   public void drawCenteredString(FontRenderer fontRendererIn, String text, int x, int y, int color) {
      fontRendererIn.drawStringWithShadow(text, (float)(x - fontRendererIn.getStringWidth(text) / 2), (float)y, color);
   }

   public void drawString(FontRenderer fontRendererIn, String text, int x, int y, int color) {
      fontRendererIn.drawStringWithShadow(text, (float)x, (float)y, color);
   }

   public static void method_209(int var0, int var1, int var2, int var3, int var4, int var5) {
      float var6 = 0.00390625F;
      float var7 = 0.00390625F;
      Tessellator var8 = Tessellator.instance;
      var8.startDrawingQuads();
      var8.addVertexWithUV((double)(var0 + 0), (double)(var1 + var5), (double)zLevel, (double)((float)(var2 + 0) * var6), (double)((float)(var3 + var5) * var7));
      var8.addVertexWithUV(
         (double)(var0 + var4), (double)(var1 + var5), (double)zLevel, (double)((float)(var2 + var4) * var6), (double)((float)(var3 + var5) * var7)
      );
      var8.addVertexWithUV((double)(var0 + var4), (double)(var1 + 0), (double)zLevel, (double)((float)(var2 + var4) * var6), (double)((float)(var3 + 0) * var7));
      var8.addVertexWithUV((double)(var0 + 0), (double)(var1 + 0), (double)zLevel, (double)((float)(var2 + 0) * var6), (double)((float)(var3 + 0) * var7));
      var8.draw();
   }

   public void drawTexturedModelRectFromIcon(int x, int y, IIcon icon, int width, int height) {
      Tessellator var6 = Tessellator.instance;
      var6.startDrawingQuads();
      var6.addVertexWithUV((double)(x + 0), (double)(y + height), (double)zLevel, (double)icon.method_313(), (double)icon.method_312());
      var6.addVertexWithUV((double)(x + width), (double)(y + height), (double)zLevel, (double)icon.method_311(), (double)icon.method_312());
      var6.addVertexWithUV((double)(x + width), (double)(y + 0), (double)zLevel, (double)icon.method_311(), (double)icon.method_310());
      var6.addVertexWithUV((double)(x + 0), (double)(y + 0), (double)zLevel, (double)icon.method_313(), (double)icon.method_310());
      var6.draw();
   }

   public static void drawModalRectWithCustomSizedTexture(int x, int y, float u, float v, int width, int height, float textureWidth, float textureHeight) {
      float var8 = 1.0F / textureWidth;
      float var9 = 1.0F / textureHeight;
      Tessellator var10 = Tessellator.instance;
      var10.startDrawingQuads();
      var10.addVertexWithUV((double)x, (double)(y + height), 0.0, (double)(u * var8), (double)((v + (float)height) * var9));
      var10.addVertexWithUV((double)(x + width), (double)(y + height), 0.0, (double)((u + (float)width) * var8), (double)((v + (float)height) * var9));
      var10.addVertexWithUV((double)(x + width), (double)y, 0.0, (double)((u + (float)width) * var8), (double)(v * var9));
      var10.addVertexWithUV((double)x, (double)y, 0.0, (double)(u * var8), (double)(v * var9));
      var10.draw();
   }

   public static void drawScaledCustomSizeModalRect(
      int x, int y, float u, float v, int uWidth, int vHeight, int width, int height, float tileWidth, float tileHeight
   ) {
      float var10 = 1.0F / tileWidth;
      float var11 = 1.0F / tileHeight;
      Tessellator var12 = Tessellator.instance;
      var12.startDrawingQuads();
      var12.addVertexWithUV((double)x, (double)(y + height), 0.0, (double)(u * var10), (double)((v + (float)vHeight) * var11));
      var12.addVertexWithUV((double)(x + width), (double)(y + height), 0.0, (double)((u + (float)uWidth) * var10), (double)((v + (float)vHeight) * var11));
      var12.addVertexWithUV((double)(x + width), (double)y, 0.0, (double)((u + (float)uWidth) * var10), (double)(v * var11));
      var12.addVertexWithUV((double)x, (double)y, 0.0, (double)(u * var10), (double)(v * var11));
      var12.draw();
   }

   public static void drawOutline(float var0, float var1, float var2, float var3, float var4, int var5) {
      drawRect(var0, var1 + var4, var0 + var4, var3 - var4, var5);
      drawRect(var2 - var4, var1 + var4, var2, var3 - var4, var5);
      drawRect(var0, var1, var2, var1 + var4, var5);
      drawRect(var0, var3 - var4, var2, var3, var5);
   }
}
