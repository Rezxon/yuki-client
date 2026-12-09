package com.cheatbreaker.client.ui.util.font;

import com.cheatbreaker.client.custom.HudCache;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CBFontRenderer extends CBFont {
   private char COLOR_CODE_START = 167;
   public CBFont.CharData[] italicChars = new CBFont.CharData[256];
   public CBFont.CharData[] boldChars = new CBFont.CharData[256];
   public CBFont.CharData[] boldItalicChars = new CBFont.CharData[256];
   private final int[] colorCode = new int[32];
   private final String string = "0123456789abcdefklmnor";
   public DynamicTexture texBold;
   public DynamicTexture texItalic;
   public DynamicTexture texItalicBold;

   public CBFontRenderer(ResourceLocation resourceLocation, float size) {
      super(resourceLocation, size);
      this.setupMinecraftColorCodes();
      this.setupBoldItalicIDs();
   }

   public float drawStringWithShadow(String text, double x, double y, int color, int shadowColor) {
      float var8 = this.drawString(text, x + 1.0, y + 1.0, shadowColor, false);
      return Math.max(var8, this.drawString(text, x, y, color, false));
   }

   public float drawStringWithShadow(String text, double x, double y, int color) {
      float var7 = this.drawString(text, x + 1.0, y + 1.0, color, true);
      return Math.max(var7, this.drawString(text, x, y, color, false));
   }

   public float drawString(String text, float x, float y, int color) {
      return this.drawString(text, (double)x, (double)y, color, false);
   }

   public float drawCenteredString(String text, float x, float y, int color) {
      return this.drawString(text, x - (float)(this.getStringWidth(text) / 2), y, color);
   }

   public float drawCenteredStringWithShadow(String text, float x, float y, int color) {
      this.drawString(text, (double)(x - (float)(this.getStringWidth(text) / 2)) + 1.0, (double)y + 1.0, color, true);
      return this.drawString(text, x - (float)(this.getStringWidth(text) / 2), y, color);
   }

   public float drawString(String text, double x, double y, int color, boolean shadow) {
      x--;
      if (text == null) {
         return 0.0F;
      } else {
         if (color == 553648127) {
            color = 16777215;
         }

         if ((color & -67108864) == 0) {
            color |= -16777216;
         }

         if (shadow) {
            color = (color & 16579836) >> 2 | color & 0xFF000000;
         }

         CBFont.CharData[] var8 = this.charData;
         float var9 = (float)(color >> 24 & 0xFF) / 255.0F;
         boolean var10 = false;
         boolean var11 = false;
         boolean var12 = false;
         boolean var13 = false;
         boolean var14 = false;
         boolean var15 = true;
         x *= 2.0;
         y = (y - 3.0) * 2.0;
         if (var15) {
            GL11.glPushMatrix();
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glEnable(3042);
            HudCache.glBlendFunc(770, 771);
            GL11.glColor4f((float)(color >> 16 & 0xFF) / 255.0F, (float)(color >> 8 & 0xFF) / 255.0F, (float)(color & 0xFF) / 255.0F, var9);
            int var16 = text.length();
            GL11.glEnable(3553);
            GL11.glBindTexture(3553, this.tex.getGlTextureId());

            for (int var17 = 0; var17 < var16; var17++) {
               char var18 = text.charAt(var17);
               if (var18 == this.COLOR_CODE_START && var17 < var16) {
                  int var19 = 21;

                  try {
                     var19 = "0123456789abcdefklmnor".indexOf(text.charAt(var17 + 1));
                  } catch (Exception var21) {
                     var21.printStackTrace();
                  }

                  if (var19 >= 16) {
                     if (var19 == 16) {
                        var10 = true;
                     } else if (var19 == 17) {
                        var11 = true;
                        if (var12) {
                           GL11.glBindTexture(3553, this.texItalicBold.getGlTextureId());
                           var8 = this.boldItalicChars;
                        } else {
                           GL11.glBindTexture(3553, this.texBold.getGlTextureId());
                           var8 = this.italicChars;
                        }
                     } else if (var19 == 18) {
                        var13 = true;
                     } else if (var19 == 19) {
                        var14 = true;
                     } else if (var19 == 20) {
                        var12 = true;
                        if (var11) {
                           GL11.glBindTexture(3553, this.texItalicBold.getGlTextureId());
                           var8 = this.boldItalicChars;
                        } else {
                           GL11.glBindTexture(3553, this.texItalic.getGlTextureId());
                           var8 = this.boldChars;
                        }
                     } else if (var19 == 21) {
                        var11 = false;
                        var12 = false;
                        var10 = false;
                        var14 = false;
                        var13 = false;
                        GL11.glColor4f((float)(color >> 16 & 0xFF) / 255.0F, (float)(color >> 8 & 0xFF) / 255.0F, (float)(color & 0xFF) / 255.0F, var9);
                        GL11.glBindTexture(3553, this.tex.getGlTextureId());
                        var8 = this.charData;
                     }
                  } else {
                     var11 = false;
                     var12 = false;
                     var10 = false;
                     var14 = false;
                     var13 = false;
                     GL11.glBindTexture(3553, this.tex.getGlTextureId());
                     var8 = this.charData;
                     if (var19 < 0 || var19 > 15) {
                        var19 = 15;
                     }

                     if (shadow) {
                        var19 += 16;
                     }

                     int var20 = this.colorCode[var19];
                     GL11.glColor4f((float)(var20 >> 16 & 0xFF) / 255.0F, (float)(var20 >> 8 & 0xFF) / 255.0F, (float)(var20 & 0xFF) / 255.0F, var9);
                  }

                  var17++;
               } else if (var18 < var8.length && var18 >= 0) {
                  GL11.glBegin(4);
                  this.drawChar(var8, var18, (float)x, (float)y + 6.0F);
                  GL11.glEnd();
                  if (var13) {
                     this.method_516(x, y + (double)(var8[var18].height / 2), x + (double)var8[var18].width - 8.0, y + (double)(var8[var18].height / 2), 1.0F);
                  }

                  if (var14) {
                     this.method_516(x, y + (double)var8[var18].height - 2.0, x + (double)var8[var18].width - 8.0, y + (double)var8[var18].height - 2.0, 1.0F);
                  }

                  x += (double)(var8[var18].width - 8 + this.charOffset);
               }
            }

            GL11.glHint(3155, 4352);
            GL11.glPopMatrix();
         }

         return (float)x / 2.0F;
      }
   }

   public String method_517(String string, double d) {
      return this.method_518(string, d, false);
   }

   public String method_518(String string, double d, boolean bl) {
      StringBuilder var5 = new StringBuilder();
      float var6 = 0.0F;
      int var7 = bl ? string.length() - 1 : 0;
      int var8 = bl ? -1 : 1;
      boolean var9 = false;
      boolean var10 = false;

      for (int var11 = var7; var11 >= 0 && var11 < string.length() && var6 < (float)d; var11 += var8) {
         char var12 = string.charAt(var11);
         double var13 = (double)this.getStringWidth(String.valueOf(var12));
         if (var9) {
            var9 = false;
            if (var12 == 'l' || var12 == 'L') {
               var10 = true;
            } else if (var12 == 'r' || var12 == 'R') {
               var10 = false;
            }
         } else if (var13 < 0.0) {
            var9 = true;
         } else {
            var6 = (float)((double)var6 + var13);
            if (var10) {
               var6++;
            }
         }

         if (var6 > (float)d) {
            break;
         }

         if (bl) {
            var5.insert(0, var12);
         } else {
            var5.append(var12);
         }
      }

      return var5.toString();
   }

   @Override
   public int getStringWidth(String text) {
      if (text == null) {
         return 0;
      } else {
         int var2 = 0;
         CBFont.CharData[] var3 = this.charData;
         boolean var4 = false;
         boolean var5 = false;
         int var6 = text.length();

         for (int var7 = 0; var7 < var6; var7++) {
            char var8 = text.charAt(var7);
            if (var8 == this.COLOR_CODE_START && var7 < var6) {
               int var9 = "0123456789abcdefklmnor".indexOf(var8);
               if (var9 < 16) {
                  var4 = false;
                  var5 = false;
               } else if (var9 == 17) {
                  var4 = true;
                  if (var5) {
                     var3 = this.boldItalicChars;
                  } else {
                     var3 = this.italicChars;
                  }
               } else if (var9 == 20) {
                  var5 = true;
                  if (var4) {
                     var3 = this.boldItalicChars;
                  } else {
                     var3 = this.boldChars;
                  }
               } else if (var9 == 21) {
                  var4 = false;
                  var5 = false;
                  var3 = this.charData;
               }

               var7++;
            } else if (var8 < var3.length && var8 >= 0) {
               var2 += var3[var8].width - 8 + this.charOffset;
            }
         }

         return var2 / 2;
      }
   }

   @Override
   public void method_589(boolean var1) {
      super.method_589(var1);
      this.setupBoldItalicIDs();
   }

   @Override
   public void method_587(boolean var1) {
      super.method_587(var1);
      this.setupBoldItalicIDs();
   }

   private void setupBoldItalicIDs() {
      this.texBold = this.setupTexture(this.font.deriveFont(1), this.antiAlias, this.fractionalMetrics, this.italicChars);
      this.texItalic = this.setupTexture(this.font.deriveFont(2), this.antiAlias, this.fractionalMetrics, this.boldChars);
      this.texItalicBold = this.setupTexture(this.font.deriveFont(3), this.antiAlias, this.fractionalMetrics, this.boldItalicChars);
   }

   private void method_516(double var1, double var3, double var5, double var7, float var9) {
      GL11.glDisable(3553);
      GL11.glLineWidth(var9);
      GL11.glBegin(1);
      GL11.glVertex2d(var1, var3);
      GL11.glVertex2d(var5, var7);
      GL11.glEnd();
      GL11.glEnable(3553);
   }

   public String method_515(String string, double width) {
      StringBuilder var4 = new StringBuilder();
      StringBuilder var5 = new StringBuilder();
      boolean var6 = false;

      for (char var10 : string.toCharArray()) {
         if (var6) {
            var4.append(var10);
            var6 = false;
         } else if (var10 == 167) {
            var4.append(var10);
            var6 = true;
         } else {
            var4.append(var10);
            int var11 = this.getStringWidth(var4.toString());
            if ((double)var11 >= width) {
               String var12 = var4.toString();
               String var13;
               String var14;
               if (var12.contains(" ")) {
                  var13 = var12.substring(0, var12.lastIndexOf(" "));
                  var14 = var12.substring(var12.lastIndexOf(" "), var12.length());
                  if (var14.startsWith(" ")) {
                     var14 = var14.replaceFirst(" ", "");
                  }
               } else {
                  var13 = var12.substring(0, var12.length() - 1);
                  var14 = var12.substring(var12.length() - 1, var12.length());
               }

               var5.append(var13).append("\n");
               String var15 = EnumChatFormatting.method_282(var4.toString());
               var4.setLength(0);
               var4.append(var14).append(var15);
            }
         }
      }

      var5.append((CharSequence)var4);
      return var5.length() == 0 ? string : var5.toString();
   }

   public List<String> wrapWords(String text, double width) {
      ArrayList var4 = new ArrayList();
      if ((double)this.getStringWidth(text) > width) {
         String[] var5 = text.split(" ");
         String var6 = "";
         char var7 = '\uffff';

         for (String var11 : var5) {
            for (int var12 = 0; var12 < var11.toCharArray().length; var12++) {
               char var13 = var11.toCharArray()[var12];
               if (var13 == this.COLOR_CODE_START && var12 < var11.toCharArray().length - 1) {
                  var7 = var11.toCharArray()[var12 + 1];
               }
            }

            if ((double)this.getStringWidth(var6 + var11 + " ") < width) {
               var6 = var6 + var11 + " ";
            } else {
               var4.add(var6);
               var6 = this.COLOR_CODE_START + var7 + var11 + " ";
            }
         }

         if (var6.length() > 0) {
            if ((double)this.getStringWidth(var6) < width) {
               var4.add(this.COLOR_CODE_START + var7 + var6 + " ");
               var6 = "";
            } else {
               for (String var16 : this.formatString(var6, width)) {
                  var4.add(var16);
               }
            }
         }
      } else {
         var4.add(text);
      }

      return var4;
   }

   public List<String> formatString(String string, double width) {
      ArrayList var4 = new ArrayList();
      String var5 = "";
      char var6 = '\uffff';
      char[] var7 = string.toCharArray();

      for (int var8 = 0; var8 < var7.length; var8++) {
         char var9 = var7[var8];
         if (var9 == this.COLOR_CODE_START && var8 < var7.length - 1) {
            var6 = var7[var8 + 1];
         }

         if ((double)this.getStringWidth(var5 + var9) < width) {
            var5 = var5 + var9;
         } else {
            var4.add(var5);
            var5 = this.COLOR_CODE_START + var6 + String.valueOf(var9);
         }
      }

      if (var5.length() > 0) {
         var4.add(var5);
      }

      return var4;
   }

   private void setupMinecraftColorCodes() {
      for (int var1 = 0; var1 < 32; var1++) {
         int var2 = (var1 >> 3 & 1) * 85;
         int var3 = (var1 >> 2 & 1) * 170 + var2;
         int var4 = (var1 >> 1 & 1) * 170 + var2;
         int var5 = (var1 & 1) * 170 + var2;
         if (var1 == 6) {
            var3 += 85;
         }

         if (var1 >= 16) {
            var3 /= 4;
            var4 /= 4;
            var5 /= 4;
         }

         this.colorCode[var1] = (var3 & 0xFF) << 16 | (var4 & 0xFF) << 8 | var5 & 0xFF;
      }
   }
}
