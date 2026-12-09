package com.cheatbreaker.client.ui.util.font;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CBFont {
   private float imgSize = (float)1048;
   public CBFont.CharData[] charData = new CBFont.CharData[256];
   public Font font;
   public boolean antiAlias;
   public boolean fractionalMetrics;
   public int fontHeight = -1;
   public int charOffset = 0;
   public DynamicTexture tex;

   public CBFont(ResourceLocation resourceLocation, float size) {
      Font var3;
      try {
         InputStream var4;
         if (Minecraft.getMinecraft() != null && Minecraft.getMinecraft().getResourceManager() != null) {
            var4 = Minecraft.getMinecraft().getResourceManager().getResource(resourceLocation).getInputStream();
         } else {
            var4 = Minecraft.getMinecraft().getMcDefaultResourcePack().getResourceStream(resourceLocation);
         }

         var3 = Font.createFont(0, var4).deriveFont(size);
      } catch (Exception var5) {
         var3 = new Font("Arial", 0, (int)size);
      }

      this.font = var3;
      this.antiAlias = true;
      this.fractionalMetrics = true;
      this.tex = this.setupTexture(this.font, this.antiAlias, this.fractionalMetrics, this.charData);
   }

   public DynamicTexture setupTexture(Font font, boolean antiAlias, boolean fractionalMetrics, CBFont.CharData[] chars) {
      BufferedImage var5 = this.generateFontImage(font, antiAlias, fractionalMetrics, chars);

      try {
         return new DynamicTexture(var5);
      } catch (Exception var7) {
         var7.printStackTrace();
         return null;
      }
   }

   private BufferedImage generateFontImage(Font font, boolean antiAlias, boolean fractionalMetrics, CBFont.CharData[] chars) {
      int var5 = (int)this.imgSize;
      BufferedImage var6 = new BufferedImage(var5, var5, 2);
      Graphics2D var7 = (Graphics2D)var6.getGraphics();
      var7.setFont(font);
      var7.setColor(new Color(255, 255, 255, 0));
      var7.fillRect(0, 0, var5, var5);
      var7.setColor(Color.WHITE);
      var7.setRenderingHint(
         RenderingHints.KEY_FRACTIONALMETRICS, fractionalMetrics ? RenderingHints.VALUE_FRACTIONALMETRICS_ON : RenderingHints.VALUE_FRACTIONALMETRICS_OFF
      );
      var7.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, antiAlias ? RenderingHints.VALUE_TEXT_ANTIALIAS_ON : RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
      var7.setRenderingHint(RenderingHints.KEY_ANTIALIASING, antiAlias ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
      FontMetrics var8 = var7.getFontMetrics();
      int var9 = 0;
      int var10 = 0;
      int var11 = 1;

      for (int var12 = 0; var12 < chars.length; var12++) {
         char var13 = (char)var12;
         CBFont.CharData var14 = new CBFont.CharData();
         Rectangle2D var15 = var8.getStringBounds(String.valueOf(var13), var7);
         var14.width = var15.getBounds().width + 8;
         var14.height = var15.getBounds().height;
         if (var10 + var14.width >= var5) {
            var10 = 0;
            var11 += var9;
            var9 = 0;
         }

         if (var14.height > var9) {
            var9 = var14.height;
         }

         var14.storedX = var10;
         var14.storedY = var11;
         if (var14.height > this.fontHeight) {
            this.fontHeight = var14.height;
         }

         chars[var12] = var14;
         var7.drawString(String.valueOf(var13), var10 + 2, var11 + var8.getAscent());
         var10 += var14.width;
      }

      return var6;
   }

   public void drawChar(CBFont.CharData[] chars, char c, float x, float y) throws ArrayIndexOutOfBoundsException {
      try {
         this.drawQuad(
            x,
            y,
            (float)chars[c].width,
            (float)chars[c].height,
            (float)chars[c].storedX,
            (float)chars[c].storedY,
            (float)chars[c].width,
            (float)chars[c].height
         );
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   private void drawQuad(float x, float y, float width, float height, float srcX, float srcY, float srcWidth, float srcHeight) {
      float var9 = srcX / this.imgSize;
      float var10 = srcY / this.imgSize;
      float var11 = srcWidth / this.imgSize;
      float var12 = srcHeight / this.imgSize;
      GL11.glTexCoord2f(var9 + var11, var10);
      GL11.glVertex2d((double)(x + width), (double)y);
      GL11.glTexCoord2f(var9, var10);
      GL11.glVertex2d((double)x, (double)y);
      GL11.glTexCoord2f(var9, var10 + var12);
      GL11.glVertex2d((double)x, (double)(y + height));
      GL11.glTexCoord2f(var9, var10 + var12);
      GL11.glVertex2d((double)x, (double)(y + height));
      GL11.glTexCoord2f(var9 + var11, var10 + var12);
      GL11.glVertex2d((double)(x + width), (double)(y + height));
      GL11.glTexCoord2f(var9 + var11, var10);
      GL11.glVertex2d((double)(x + width), (double)y);
   }

   public int method_588(String var1) {
      return this.getHeight();
   }

   public int getHeight() {
      return (this.fontHeight - 8) / 2;
   }

   public int getStringWidth(String text) {
      int var2 = 0;

      for (char var6 : text.toCharArray()) {
         if (var6 < this.charData.length && var6 >= 0) {
            var2 += this.charData[var6].width - 8 + this.charOffset;
         }
      }

      return var2 / 2;
   }

   public boolean isAntiAlias() {
      return this.antiAlias;
   }

   public void method_589(boolean var1) {
      if (this.antiAlias != var1) {
         this.antiAlias = var1;
         this.tex = this.setupTexture(this.font, var1, this.fractionalMetrics, this.charData);
      }
   }

   public boolean isFractionalMetrics() {
      return this.fractionalMetrics;
   }

   public void method_587(boolean var1) {
      if (this.fractionalMetrics != var1) {
         this.fractionalMetrics = var1;
         this.tex = this.setupTexture(this.font, this.antiAlias, var1, this.charData);
      }
   }

   public Font getFont() {
      return this.font;
   }

   public void setFont(Font font) {
      this.font = font;
      this.tex = this.setupTexture(font, this.antiAlias, this.fractionalMetrics, this.charData);
   }

   public class CharData {
      public int width;
      public int height;
      public int storedX;
      public int storedY;
   }
}
