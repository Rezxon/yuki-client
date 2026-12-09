package net.minecraft.client.gui;

import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.util.font.CachedString;
import com.cheatbreaker.client.util.font.GlyphPage;
import com.cheatbreaker.client.util.font.StringCache;
import com.cheatbreaker.client.util.font.StringCacheKey;
import com.cheatbreaker.shaded.it.unimi.dsi.fastutil.objects.ObjectIterator;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.src.CustomColorizer;
import net.minecraft.src.FontUtils;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class FontRenderer implements IResourceManagerReloadListener {
   private static final ResourceLocation[] unicodePageLocations = new ResourceLocation[256];
   private float[] charWidth = new float[256];
   public int FONT_HEIGHT = 9;
   public Random fontRandom = new Random();
   private byte[] glyphWidth = new byte[65536];
   public int[] colorCode = new int[32];
   private ResourceLocation locationFontTexture;
   private final TextureManager renderEngine;
   private float blue;
   private float posX;
   private boolean bidiFlag;
   private boolean unicodeFlag;
   private float posY;
   private float green;
   private float posY_2;
   private float red;
   private int textColor;
   private boolean bidiFlag_2;
   private boolean field_784;
   private boolean italicStyle;
   private boolean boldStyle;
   private boolean randomStyle;
   public GameSettings gameSettings;
   public ResourceLocation resourceLocation;
   public boolean randomStyle_2 = true;
   public float alpha = 1.0F;
   private ResourceLocation locationFontTextureBase;
   private int field_786;
   private int field_787;
   private boolean[] booleanArray;
   private final StringCache stringCache = new StringCache();
   private List list;
   private long field_791;

   public FontRenderer(GameSettings par1GameSettings, ResourceLocation par2ResourceLocation, TextureManager par3TextureManager, boolean par4) {
      this.gameSettings = par1GameSettings;
      this.resourceLocation = par2ResourceLocation;
      this.locationFontTexture = par2ResourceLocation;
      this.renderEngine = par3TextureManager;
      this.bidiFlag = par4;
      this.locationFontTexture = FontUtils.getHdFontLocation(this.resourceLocation);

      for (int var5 = 0; var5 < 32; var5++) {
         int var6 = (var5 >> 3 & 1) * 85;
         int var7 = (var5 >> 2 & 1) * 170 + var6;
         int var8 = (var5 >> 1 & 1) * 170 + var6;
         int var9 = (var5 >> 0 & 1) * 170 + var6;
         if (var5 == 6) {
            var7 += 85;
         }

         if (par1GameSettings.anaglyph) {
            int var10 = (var7 * 30 + var8 * 59 + var9 * 11) / 100;
            int var11 = (var7 * 30 + var8 * 70) / 100;
            int var12 = (var7 * 30 + var9 * 70) / 100;
            var7 = var10;
            var8 = var11;
            var9 = var12;
         }

         if (var5 >= 16) {
            var7 /= 4;
            var8 /= 4;
            var9 /= 4;
         }

         this.colorCode[var5] = (var7 & 0xFF) << 16 | (var8 & 0xFF) << 8 | var9 & 0xFF;
      }

      this.readGlyphSizes();
   }

   @Override
   public void onResourceManagerReload(IResourceManager par1ResourceManager) {
      this.stringCache.clear();
      this.locationFontTexture = FontUtils.getHdFontLocation(this.resourceLocation);

      for (int var2 = 0; var2 < unicodePageLocations.length; var2++) {
         unicodePageLocations[var2] = null;
      }

      this.readFontTexture();
      this.readGlyphSizes();
   }

   private void readFontTexture() {
      BufferedImage var1;
      try {
         var1 = ImageIO.read(this.getResourceInputStream(this.locationFontTexture));
      } catch (IOException var22) {
         throw new RuntimeException(var22);
      }

      Properties var2 = FontUtils.readFontProperties(this.locationFontTexture);
      int var3 = var1.getWidth();
      int var4 = var1.getHeight();
      int var5 = var3 / 16;
      int var6 = var4 / 16;
      float var7 = (float)var3 / 128.0F;
      float var8 = Config.limit(var7, 1.0F, 2.0F);
      this.alpha = 1.0F / var8;
      float var9 = FontUtils.readFloat(var2, "offsetBold", -1.0F);
      if (var9 >= 0.0F) {
         this.alpha = var9;
      }

      int[] var10 = new int[var3 * var4];
      var1.getRGB(0, 0, var3, var4, var10, 0, var3);

      for (int var11 = 0; var11 < 256; var11++) {
         int var12 = var11 % 16;
         int var13 = var11 / 16;
         boolean var14 = false;

         int var15;
         for (var15 = var5 - 1; var15 >= 0; var15--) {
            int var16 = var12 * var5 + var15;
            boolean var17 = true;

            for (int var18 = 0; var18 < var6 && var17; var18++) {
               int var19 = (var13 * var6 + var18) * var3;
               int var20 = var10[var16 + var19];
               int var21 = var20 >> 24 & 0xFF;
               if (var21 > 16) {
                  var17 = false;
               }
            }

            if (!var17) {
               break;
            }
         }

         if (var11 == 65) {
            var11 = var11;
         }

         if (var11 == 32) {
            if (var5 <= 8) {
               var15 = (int)(2.0F * var7);
            } else {
               var15 = (int)(1.5F * var7);
            }
         }

         this.charWidth[var11] = (float)(var15 + 1) / var7 + 1.0F;
      }

      FontUtils.readCustomCharWidths(var2, this.charWidth);
   }

   private void readGlyphSizes() {
      try {
         InputStream var1 = this.getResourceInputStream(new ResourceLocation("font/glyph_sizes.bin"));
         var1.read(this.glyphWidth);
      } catch (IOException var21) {
         throw new RuntimeException(var21);
      }
   }

   private float renderCharAtPos(int par1, char par2, boolean par3) {
      if (par2 == ' ') {
         this.method_479();
         return !this.bidiFlag ? this.charWidth[par2] : 4.0F;
      } else {
         return "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                     .indexOf(par2)
                  != -1
               && !this.bidiFlag
            ? this.renderDefaultChar(par1, par3)
            : this.renderUnicodeChar(par2, par3);
      }
   }

   private float renderDefaultChar(int par1, boolean par2) {
      if (this.locationFontTextureBase == null && !this.booleanArray[this.field_786]) {
         this.locationFontTextureBase = this.locationFontTexture;
         if (!Tessellator.instance.isDrawing) {
            int var3 = GL11.glGenLists(1);
            this.list.add(new GlyphPage(var3, this.locationFontTextureBase));
            GL11.glNewList(var3, 4864);
            Tessellator.instance.startDrawingQuads();
         }
      }

      if (this.locationFontTextureBase == this.locationFontTexture) {
         float var7 = (float)(par1 % 16 * 8);
         float var4 = (float)(par1 / 16 * 8);
         float var5 = par2 ? 1.0F : 0.0F;
         float var6 = 7.99F;
         this.method_481();
         Tessellator.instance.setTextureUV((double)(var7 / 128.0F), (double)(var4 / 128.0F));
         Tessellator.instance.addVertex((double)(this.blue + var5), (double)this.posX, 0.0);
         Tessellator.instance.setTextureUV((double)(var7 / 128.0F), (double)((var4 + 7.99F) / 128.0F));
         Tessellator.instance.addVertex((double)(this.blue - var5), (double)(this.posX + 7.99F), 0.0);
         Tessellator.instance.setTextureUV((double)((var7 + var6 - 1.0F) / 128.0F), (double)((var4 + 7.99F) / 128.0F));
         Tessellator.instance.addVertex((double)(this.blue + var6 - 1.0F - var5), (double)(this.posX + 7.99F), 0.0);
         Tessellator.instance.setTextureUV((double)((var7 + var6 - 1.0F) / 128.0F), (double)(var4 / 128.0F));
         Tessellator.instance.addVertex((double)(this.blue + var6 - 1.0F + var5), (double)this.posX, 0.0);
         this.method_479();
      }

      return this.charWidth[par1];
   }

   private ResourceLocation getUnicodePageLocation(int par1) {
      if (unicodePageLocations[par1] == null) {
         unicodePageLocations[par1] = new ResourceLocation(String.format("textures/font/unicode_page_%02x.png", par1));
         unicodePageLocations[par1] = FontUtils.getHdFontLocation(unicodePageLocations[par1]);
      }

      return unicodePageLocations[par1];
   }

   private float renderUnicodeChar(char par1, boolean par2) {
      if (this.glyphWidth[par1] == 0) {
         this.method_479();
         return 0.0F;
      } else {
         ResourceLocation var3 = this.getUnicodePageLocation(par1 / 256);
         int var4 = this.glyphWidth[par1] >>> 4;
         int var5 = this.glyphWidth[par1] & 15;
         var4 &= 15;
         float var6 = (float)var4;
         float var7 = (float)(var5 + 1);
         if (this.locationFontTextureBase == null && !this.booleanArray[this.field_786]) {
            this.locationFontTextureBase = var3;
            if (!Tessellator.instance.isDrawing) {
               int var8 = GL11.glGenLists(1);
               this.list.add(new GlyphPage(var8, this.locationFontTextureBase));
               GL11.glNewList(var8, 4864);
               Tessellator.instance.startDrawingQuads();
            }
         }

         if (this.locationFontTextureBase == var3) {
            float var13 = (float)(par1 % 16 * 16) + var6;
            float var9 = (float)((par1 & 255) / 16 * 16);
            float var10 = var7 - var6 - 0.02F;
            float var11 = par2 ? 1.0F : 0.0F;
            this.method_481();
            Tessellator.instance.setTextureUV((double)(var13 / 256.0F), (double)(var9 / 256.0F));
            Tessellator.instance.addVertex((double)(this.blue + var11), (double)this.posX, 0.0);
            Tessellator.instance.setTextureUV((double)(var13 / 256.0F), (double)((var9 + 15.98F) / 256.0F));
            Tessellator.instance.addVertex((double)(this.blue - var11), (double)(this.posX + 7.99F), 0.0);
            Tessellator.instance.setTextureUV((double)((var13 + var10) / 256.0F), (double)((var9 + 15.98F) / 256.0F));
            Tessellator.instance.addVertex((double)(this.blue + var10 / 2.0F - var11), (double)(this.posX + 7.99F), 0.0);
            Tessellator.instance.setTextureUV((double)((var13 + var10) / 256.0F), (double)(var9 / 256.0F));
            Tessellator.instance.addVertex((double)(this.blue + var10 / 2.0F + var11), (double)this.posX, 0.0);
            this.method_479();
         }

         return (var7 - var6) / 2.0F + 1.0F;
      }
   }

   public int drawStringWithShadow(String par1Str, float par2, float par3, int par4) {
      return this.drawString(par1Str, par2, par3, par4, true);
   }

   public int drawStringWithShadow(String text, int x, int y, int color) {
      int var5 = this.getStringWidth(text);
      return this.drawString(text, (float)(x - var5 / 2), (float)y, color, true);
   }

   public int drawCenteredStringWithShadow(String par1Str, float par2, float par3, int par4) {
      int var5 = this.getStringWidth(par1Str);
      return this.drawString(par1Str, par2 - (float)(var5 / 2), par3, par4, false);
   }

   public int drawString(String text, int x, int y, int color) {
      return !this.randomStyle_2 ? 0 : this.drawString(text, (float)x, (float)y, color, false);
   }

   public int drawString(String par1Str, float par2, float par3, int par4, boolean par5) {
      par1Str = NameSpoofModule.spoofRenderedText(par1Str);
      this.enableAlpha();
      this.resetStyles();
      int var7;
      if (par5) {
         var7 = this.renderString(par1Str, par2 + 1.0F, par3 + 1.0F, par4, true);
         var7 = Math.max(var7, this.renderString(par1Str, par2, par3, par4, false));
      } else {
         var7 = this.renderString(par1Str, par2, par3, par4, false);
      }

      return var7;
   }

   public void drawChromaString(String text, float xIn, float y) {
      text = NameSpoofModule.spoofRenderedText(text);
      float x = xIn;

      for (char textChar : text.toCharArray()) {
         long l = System.currentTimeMillis() - (long)(x * 50.0F - y * 50.0F);
         int i = Color.HSBtoRGB((float)(l % 10000L) / 10000.0F, 1.0F, 1.0F);
         String tmp = String.valueOf(textChar);
         this.drawString(tmp, x, y, i, true);
         x += (float)((int)((float)this.getCharWidth(textChar) * 1.0F));
      }
   }

   private String bidiReorder(String var1) {
      try {
         Bidi var2 = new Bidi(new ArabicShaping(8).shape(var1), 127);
         var2.setReorderingMode(0);
         return var2.writeReordered(2);
      } catch (ArabicShapingException var31) {
         return var1;
      }
   }

   private void resetStyles() {
      this.bidiFlag_2 = false;
      this.field_784 = false;
      this.italicStyle = false;
      this.boldStyle = false;
      this.randomStyle = false;
   }

   private void method_480(String var1, boolean var2, int var3) {
      CachedString var4 = this.stringCache.method_302(var1, var3, var2);
      if (var4 != null) {
         var4.method_509(this.field_791);
         GL11.glPushMatrix();
         GL11.glTranslatef(this.blue, this.posX, 0.0F);
         var4.method_508();
         GL11.glPopMatrix();
         this.blue = this.blue + var4.method_506();
      } else {
         float var5 = this.blue;
         float var6 = this.posX;
         this.blue = 0.0F;
         this.posX = 0.0F;
         this.list = new ArrayList();
         this.booleanArray = new boolean[var1.length()];
         this.field_787 = var1.length();
         boolean var7 = false;

         while (this.field_787 >= 0) {
            if (this.field_787 == 0) {
               this.field_787 = -1;
            }

            this.blue = 0.0F;
            this.locationFontTextureBase = null;
            this.textColor = -1;
            this.resetStyles();

            for (this.field_786 = 0; this.field_786 < var1.length(); this.field_786++) {
               char var8 = var1.charAt(this.field_786);
               if (var8 == 167 && this.field_786 + 1 < var1.length()) {
                  int var9 = "0123456789abcdefklmnor".indexOf(Character.toLowerCase(var1.charAt(this.field_786 + 1)));
                  if (var9 < 16) {
                     this.bidiFlag_2 = false;
                     this.field_784 = false;
                     this.randomStyle = false;
                     this.boldStyle = false;
                     this.italicStyle = false;
                     if (var9 < 0 || var9 > 15) {
                        var9 = 15;
                     }

                     if (var2) {
                        var9 += 16;
                     }

                     int var10 = this.colorCode[var9];
                     if (Config.method_394()) {
                        var10 = CustomColorizer.getTextColor(var9, var10);
                     }

                     this.textColor = var10;
                  } else if (var9 == 16) {
                     this.bidiFlag_2 = true;
                     var7 = true;
                  } else if (var9 == 17) {
                     this.field_784 = true;
                  } else if (var9 == 18) {
                     this.randomStyle = true;
                  } else if (var9 == 19) {
                     this.boldStyle = true;
                  } else if (var9 == 20) {
                     this.italicStyle = true;
                  } else if (var9 == 21) {
                     this.bidiFlag_2 = false;
                     this.field_784 = false;
                     this.randomStyle = false;
                     this.boldStyle = false;
                     this.italicStyle = false;
                     this.textColor = -1;
                  }

                  this.method_479();
                  this.field_786++;
                  this.method_479();
               } else {
                  int var9 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                     .indexOf(var8);
                  if (this.bidiFlag_2 && var9 != -1) {
                     int var10;
                     do {
                        var10 = this.fontRandom.nextInt(this.charWidth.length);
                     } while ((int)this.charWidth[var9] != (int)this.charWidth[var10]);

                     var9 = var10;
                  }

                  float var11 = var9 != -1 && !this.bidiFlag ? this.alpha : 0.5F;
                  boolean var12 = (var8 == 0 || var9 == -1 || this.bidiFlag) && var2;
                  if (var12) {
                     this.blue -= var11;
                     this.posX -= var11;
                  }

                  float var13 = this.renderCharAtPos(var9, var8, this.italicStyle);
                  if (var12) {
                     this.blue += var11;
                     this.posX += var11;
                  }

                  if (this.field_784) {
                     this.blue += var11;
                     if (var12) {
                        this.blue -= var11;
                        this.posX -= var11;
                     }

                     this.renderCharAtPos(var9, var8, this.italicStyle);
                     this.blue -= var11;
                     if (var12) {
                        this.blue += var11;
                        this.posX += var11;
                     }

                     var13 += var11;
                  }

                  if (this.field_787 == -1 && (this.randomStyle || this.boldStyle)) {
                     if (!Tessellator.instance.isDrawing) {
                        int var14 = GL11.glGenLists(1);
                        this.list.add(new GlyphPage(var14, (ResourceLocation)null));
                        GL11.glNewList(var14, 4864);
                        Tessellator.instance.startDrawingQuads();
                     }

                     this.method_481();
                     if (this.randomStyle) {
                        Tessellator.instance.addVertex((double)this.blue, (double)(this.posX + (float)(this.FONT_HEIGHT / 2)), 0.0);
                        Tessellator.instance.addVertex((double)(this.blue + var13), (double)(this.posX + (float)(this.FONT_HEIGHT / 2)), 0.0);
                        Tessellator.instance.addVertex((double)(this.blue + var13), (double)(this.posX + (float)(this.FONT_HEIGHT / 2) - 1.0F), 0.0);
                        Tessellator.instance.addVertex((double)this.blue, (double)(this.posX + (float)(this.FONT_HEIGHT / 2) - 1.0F), 0.0);
                     }

                     if (this.boldStyle) {
                        Tessellator.instance.addVertex((double)(this.blue - 1.0F), (double)(this.posX + (float)this.FONT_HEIGHT), 0.0);
                        Tessellator.instance.addVertex((double)(this.blue + var13), (double)(this.posX + (float)this.FONT_HEIGHT), 0.0);
                        Tessellator.instance.addVertex((double)(this.blue + var13), (double)(this.posX + (float)this.FONT_HEIGHT - 1.0F), 0.0);
                        Tessellator.instance.addVertex((double)(this.blue - 1.0F), (double)(this.posX + (float)this.FONT_HEIGHT - 1.0F), 0.0);
                     }
                  }

                  this.blue += var13;
               }
            }

            if (Tessellator.instance.isDrawing) {
               Tessellator.instance.draw();
               GL11.glEndList();
            }
         }

         var4 = new CachedString(this.list, this.blue, this.field_791, var7);
         this.stringCache.put(new StringCacheKey(var1, var3, var2), var4);
         GL11.glPushMatrix();
         GL11.glTranslatef(var5, var6, 0.0F);
         var4.method_508();
         GL11.glPopMatrix();
         this.list = null;
         this.blue += var5;
      }
   }

   private void method_479() {
      if (!this.booleanArray[this.field_786]) {
         this.booleanArray[this.field_786] = true;
         this.field_787--;
      }
   }

   private void method_481() {
      if (this.textColor == -1) {
         Tessellator.instance.setColorRGBA_F(this.posY, this.green, this.posY_2, this.red);
      } else {
         Tessellator.instance
            .setColorRGBA_F(
               (float)(this.textColor >> 16) / 255.0F, (float)(this.textColor >> 8 & 0xFF) / 255.0F, (float)(this.textColor & 0xFF) / 255.0F, this.red
            );
      }
   }

   private int renderStringAligned(String par1Str, int par2, int par3, int par4, int par5, boolean par6) {
      if (this.unicodeFlag) {
         int var7 = this.getStringWidthRaw(this.bidiReorder(par1Str));
         par2 = par2 + par4 - var7;
      }

      return this.renderString(par1Str, (float)par2, (float)par3, par5, par6);
   }

   private int renderString(String par1Str, float par2, float par3, int par4, boolean par5) {
      if (par1Str == null) {
         return 0;
      } else {
         if (this.unicodeFlag) {
            par1Str = this.bidiReorder(par1Str);
         }

         if ((par4 & -67108864) == 0) {
            par4 |= -16777216;
         }

         if (par5) {
            par4 = (par4 & 16579836) >> 2 | par4 & 0xFF000000;
         }

         this.posY = (float)(par4 >> 16 & 0xFF) / 255.0F;
         this.green = (float)(par4 >> 8 & 0xFF) / 255.0F;
         this.posY_2 = (float)(par4 & 0xFF) / 255.0F;
         this.red = (float)(par4 >> 24 & 0xFF) / 255.0F;
         this.blue = par2;
         this.posX = par3;
         this.method_480(par1Str, par5, par4);
         return (int)this.blue;
      }
   }

   public int getStringWidth(String par1Str) {
      return this.getStringWidthRaw(NameSpoofModule.spoofRenderedText(par1Str));
   }

   private int getStringWidthRaw(String par1Str) {
      if (par1Str == null) {
         return 0;
      } else {
         float var2 = 0.0F;
         boolean var3 = false;

         for (int var4 = 0; var4 < par1Str.length(); var4++) {
            char var5 = par1Str.charAt(var4);
            float var6 = this.getCharWidthFloat(var5);
            if (var6 < 0.0F && var4 < par1Str.length() - 1) {
               var5 = par1Str.charAt(++var4);
               if (var5 == 'l' || var5 == 'L') {
                  var3 = true;
               } else if (var5 == 'r' || var5 == 'R') {
                  var3 = false;
               }

               var6 = 0.0F;
            }

            var2 += var6;
            if (var3 && var6 > 0.0F) {
               var2 += this.bidiFlag ? 1.0F : this.alpha;
            }
         }

         return (int)var2;
      }
   }

   public int getCharWidth(char par1) {
      return Math.round(this.getCharWidthFloat(par1));
   }

   private float getCharWidthFloat(char par1) {
      if (par1 == 167) {
         return -1.0F;
      } else if (par1 == ' ') {
         return this.charWidth[32];
      } else {
         int var2 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
            .indexOf(par1);
         if (par1 > 0 && var2 != -1 && !this.bidiFlag) {
            return this.charWidth[var2];
         } else if (this.glyphWidth[par1] != 0) {
            int var3 = this.glyphWidth[par1] >>> 4;
            int var4 = this.glyphWidth[par1] & 15;
            var3 &= 15;
            var4++;
            return (float)((var4 - var3) / 2 + 1);
         } else {
            return 0.0F;
         }
      }
   }

   public String trimStringToWidth(String par1Str, int par2) {
      return this.trimStringToWidth(par1Str, par2, false);
   }

   public String trimStringToWidth(String par1Str, int par2, boolean par3) {
      return this.trimStringToWidthRaw(NameSpoofModule.spoofRenderedText(par1Str), par2, par3);
   }

   private String trimStringToWidthRaw(String par1Str, int par2, boolean par3) {
      StringBuilder var4 = new StringBuilder();
      float var5 = 0.0F;
      int var6 = par3 ? par1Str.length() - 1 : 0;
      int var7 = par3 ? -1 : 1;
      boolean var8 = false;
      boolean var9 = false;

      for (int var10 = var6; var10 >= 0 && var10 < par1Str.length() && var5 < (float)par2; var10 += var7) {
         char var11 = par1Str.charAt(var10);
         float var12 = this.getCharWidthFloat(var11);
         if (var8) {
            var8 = false;
            if (var11 == 'l' || var11 == 'L') {
               var9 = true;
            } else if (var11 == 'r' || var11 == 'R') {
               var9 = false;
            }
         } else if (var12 < 0.0F) {
            var8 = true;
         } else {
            var5 += var12;
            if (var9) {
               var5++;
            }
         }

         if (var5 > (float)par2) {
            break;
         }

         if (par3) {
            var4.insert(0, var11);
         } else {
            var4.append(var11);
         }
      }

      return var4.toString();
   }

   private String trimStringNewline(String par1Str) {
      while (par1Str != null && par1Str.endsWith("\n")) {
         par1Str = par1Str.substring(0, par1Str.length() - 1);
      }

      return par1Str;
   }

   public void drawSplitString(String str, int x, int y, int wrapWidth, int textColor) {
      this.resetStyles();
      this.textColor = textColor;
      str = NameSpoofModule.spoofRenderedText(this.trimStringNewline(str));
      this.renderSplitString(str, x, y, wrapWidth, false);
   }

   private void renderSplitString(String str, int x, int y, int wrapWidth, boolean addShadow) {
      for (String var8 : (Iterable<String>)(Iterable)this.listFormattedStringToWidthRaw(str, wrapWidth)) {
         this.renderStringAligned(var8, x, y, wrapWidth, this.textColor, addShadow);
         y += this.FONT_HEIGHT;
      }
   }

   public int splitStringWidth(String par1Str, int par2) {
      return this.FONT_HEIGHT * this.listFormattedStringToWidth(par1Str, par2).size();
   }

   public void setBidiFlag(boolean par1) {
      this.bidiFlag = par1;
   }

   public boolean getBidiFlag() {
      return this.bidiFlag;
   }

   public void setUnicodeFlag(boolean par1) {
      this.unicodeFlag = par1;
   }

   public List listFormattedStringToWidth(String str, int wrapWidth) {
      return this.listFormattedStringToWidthRaw(NameSpoofModule.spoofRenderedText(str), wrapWidth);
   }

   private List listFormattedStringToWidthRaw(String str, int wrapWidth) {
      return Arrays.asList(this.wrapFormattedStringToWidthRaw(str, wrapWidth).split("\n"));
   }

   public String wrapFormattedStringToWidth(String str, int wrapWidth) {
      return this.wrapFormattedStringToWidthRaw(NameSpoofModule.spoofRenderedText(str), wrapWidth);
   }

   private String wrapFormattedStringToWidthRaw(String str, int wrapWidth) {
      int var3 = this.sizeStringToWidth(str, wrapWidth);
      if (str.length() <= var3) {
         return str;
      } else {
         String var4 = str.substring(0, var3);
         char var5 = str.charAt(var3);
         boolean var6 = var5 == ' ' || var5 == '\n';
         String var7 = getFormatFromString(var4) + str.substring(var3 + (var6 ? 1 : 0));
         return var4 + "\n" + this.wrapFormattedStringToWidthRaw(var7, wrapWidth);
      }
   }

   private int sizeStringToWidth(String str, int wrapWidth) {
      int var3 = str.length();
      float var4 = 0.0F;
      int var5 = 0;
      int var6 = -1;

      for (boolean var7 = false; var5 < var3; var5++) {
         char var8 = str.charAt(var5);
         switch (var8) {
            case '\n':
               var5--;
               break;
            case ' ':
               var6 = var5;
            default:
               var4 += this.getCharWidthFloat(var8);
               if (var7) {
                  var4++;
               }
               break;
            case '§':
               if (var5 < var3 - 1) {
                  char var9 = str.charAt(++var5);
                  if (var9 == 'l' || var9 == 'L') {
                     var7 = true;
                  } else if (var9 == 'r' || var9 == 'R' || isFormatColor(var9)) {
                     var7 = false;
                  }
               }
         }

         if (var8 == '\n') {
            var6 = ++var5;
            break;
         }

         if (var4 > (float)wrapWidth) {
            break;
         }
      }

      return var5 != var3 && var6 != -1 && var6 < var5 ? var6 : var5;
   }

   private static boolean isFormatColor(char colorChar) {
      return colorChar >= '0' && colorChar <= '9' || colorChar >= 'a' && colorChar <= 'f' || colorChar >= 'A' && colorChar <= 'F';
   }

   private static boolean isFormatSpecial(char formatChar) {
      return formatChar >= 'k' && formatChar <= 'o' || formatChar >= 'K' && formatChar <= 'O' || formatChar == 'r' || formatChar == 'R';
   }

   private static String getFormatFromString(String par0Str) {
      String var1 = "";
      int var2 = -1;
      int var3 = par0Str.length();

      while ((var2 = par0Str.indexOf(167, var2 + 1)) != -1) {
         if (var2 < var3 - 1) {
            char var4 = par0Str.charAt(var2 + 1);
            if (isFormatColor(var4)) {
               var1 = "§" + var4;
            } else if (isFormatSpecial(var4)) {
               var1 = var1 + "§" + var4;
            }
         }
      }

      return var1;
   }

   public boolean getUnicodeFlag() {
      return this.unicodeFlag;
   }

   public void enableAlpha() {
      GL11.glEnable(3008);
   }

   public InputStream getResourceInputStream(ResourceLocation location) throws FileNotFoundException {
      return Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream();
   }

   public void method_478() {
      byte var1 = 10;
      long var2 = this.field_791 - (long)(20 * var1);
      ObjectIterator var4 = this.stringCache.values().iterator();

      while (var4.hasNext()) {
         CachedString var5 = (CachedString)var4.next();
         if (var5.method_504() || var5.method_505() < var2) {
            var5.method_507();
            var4.remove();
         }
      }

      if (this.field_791 % 50L == 0L) {
         this.stringCache.trim();
      }

      this.field_791++;
   }
}
