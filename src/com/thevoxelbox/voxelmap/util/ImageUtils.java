package com.thevoxelbox.voxelmap.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ImageUtils {
   public static BufferedImage createBufferedImageFromGLID(int id) {
      GL11.glBindTexture(3553, id);
      return createBufferedImageFromCurrentGLImage();
   }

   public static BufferedImage createBufferedImageFromCurrentGLImage() {
      int var0 = GL11.glGetTexLevelParameteri(3553, 0, 4096);
      int var1 = GL11.glGetTexLevelParameteri(3553, 0, 4097);
      ByteBuffer var2 = ByteBuffer.allocateDirect(var0 * var1 * 4).order(ByteOrder.nativeOrder());
      GL11.glGetTexImage(3553, 0, 6408, 5121, var2);
      BufferedImage var3 = new BufferedImage(var0, var1, 6);
      ((Buffer)var2).position(0);
      byte[] var4 = new byte[var2.remaining()];
      var2.get(var4);

      for (int var5 = 0; var5 < var0; var5++) {
         for (int var6 = 0; var6 < var1; var6++) {
            int var7 = var6 * var0 * 4 + var5 * 4;
            byte var8 = 0;
            int var9 = var8 | (var4[var7 + 2] & 255) << 0;
            var9 |= (var4[var7 + 1] & 255) << 8;
            var9 |= (var4[var7 + 0] & 255) << 16;
            var9 |= (var4[var7 + 3] & 255) << 24;
            var3.setRGB(var5, var6, var9);
         }
      }

      return var3;
   }

   public static BufferedImage blankImage(String path, int w, int h) {
      return blankImage(path, w, h, 64, 32);
   }

   public static BufferedImage blankImage(String path, int w, int h, int imageWidth, int imageHeight) {
      return blankImage(path, w, h, imageWidth, imageHeight, 0, 0, 0, 0);
   }

   public static BufferedImage blankImage(String path, int w, int h, int r, int g, int b, int a) {
      return blankImage(path, w, h, 64, 32, r, g, b, a);
   }

   public static BufferedImage blankImage(String path, int w, int h, int imageWidth, int imageHeight, int r, int g, int b, int a) {
      try {
         InputStream var9 = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation(path)).getInputStream();
         BufferedImage var10 = ImageIO.read(var9);
         var9.close();
         BufferedImage var11 = new BufferedImage(w * var10.getWidth() / imageWidth, h * var10.getWidth() / imageWidth, 6);
         Graphics2D var12 = var11.createGraphics();
         var12.setColor(new Color(r, g, b, a));
         var12.fillRect(0, 0, var11.getWidth(), var11.getHeight());
         var12.dispose();
         return var11;
      } catch (Exception var13) {
         System.err.println("Failed getting mob: " + path + " - " + var13.getLocalizedMessage());
         var13.printStackTrace();
         return null;
      }
   }

   public static BufferedImage blankImage(BufferedImage mobSkin, int w, int h) {
      return blankImage(mobSkin, w, h, 64, 32);
   }

   public static BufferedImage blankImage(BufferedImage mobSkin, int w, int h, int imageWidth, int imageHeight) {
      return blankImage(mobSkin, w, h, imageWidth, imageHeight, 0, 0, 0, 0);
   }

   public static BufferedImage blankImage(BufferedImage mobSkin, int w, int h, int r, int g, int b, int a) {
      return blankImage(mobSkin, w, h, 64, 32, r, g, b, a);
   }

   public static BufferedImage blankImage(BufferedImage mobSkin, int w, int h, int imageWidth, int imageHeight, int r, int g, int b, int a) {
      BufferedImage var9 = new BufferedImage(w * mobSkin.getWidth() / imageWidth, h * mobSkin.getWidth() / imageWidth, 6);
      Graphics2D var10 = var9.createGraphics();
      var10.setColor(new Color(r, g, b, a));
      var10.fillRect(0, 0, var9.getWidth(), var9.getHeight());
      var10.dispose();
      return var9;
   }

   public static BufferedImage addCharacter(BufferedImage image, String character) {
      Graphics2D var2 = image.createGraphics();
      var2.setColor(new Color(0, 0, 0, 255));
      var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var2.setFont(new Font("Arial", 0, image.getHeight()));
      FontMetrics var3 = var2.getFontMetrics();
      int var4 = (image.getWidth() - var3.stringWidth("?")) / 2;
      int var5 = var3.getAscent() + (image.getHeight() - (var3.getAscent() + var3.getDescent())) / 2;
      var2.drawString("?", var4, var5);
      var2.dispose();
      return image;
   }

   public static BufferedImage loadImage(ResourceLocation resourceLocation, int x, int y, int w, int h) {
      return loadImage(resourceLocation, x, y, w, h, 64, 32);
   }

   public static BufferedImage loadImage(ResourceLocation resourceLocation, int x, int y, int w, int h, int imageWidth, int imageHeight) {
      try {
         InputStream var7 = Minecraft.getMinecraft().getResourceManager().getResource(resourceLocation).getInputStream();
         BufferedImage var8 = ImageIO.read(var7);
         var7.close();
         return loadImage(var8, x, y, w, h, imageWidth, imageHeight);
      } catch (Exception var9) {
         System.err.println("Failed getting mob: " + resourceLocation.toString() + " - " + var9.getLocalizedMessage());
         return null;
      }
   }

   public static BufferedImage loadImage(BufferedImage mobSkin, int x, int y, int w, int h) {
      return loadImage(mobSkin, x, y, w, h, 64, 32);
   }

   public static BufferedImage loadImage(BufferedImage mobSkin, int x, int y, int w, int h, int imageWidth, int imageHeight) {
      if (mobSkin.getType() != 6) {
         BufferedImage var7 = new BufferedImage(mobSkin.getWidth(), mobSkin.getHeight(), 6);
         Graphics2D var8 = var7.createGraphics();
         var8.drawImage(mobSkin, 0, 0, mobSkin.getWidth(), mobSkin.getHeight(), null);
         var8.dispose();
         mobSkin = var7;
      }

      float var9 = (float)(mobSkin.getWidth(null) / imageWidth);
      return mobSkin.getSubimage((int)((float)x * var9), (int)((float)y * var9), (int)((float)w * var9), (int)((float)h * var9));
   }

   public static BufferedImage addImages(BufferedImage base, BufferedImage overlay, float x, int y, int baseWidth, int baseHeight) {
      int var6 = base.getWidth() / baseWidth;
      Graphics var7 = base.getGraphics();
      var7.drawImage(overlay, (int)(x * (float)var6), y * var6, null);
      var7.dispose();
      return base;
   }

   public static BufferedImage scaleImage(BufferedImage image, float scaleBy) {
      BufferedImage var2 = new BufferedImage((int)((float)image.getWidth() * scaleBy), (int)((float)image.getHeight() * scaleBy), image.getType());
      Graphics2D var3 = var2.createGraphics();
      var3.drawImage(image, 0, 0, (int)((float)image.getWidth() * scaleBy), (int)((float)image.getHeight() * scaleBy), null);
      var3.dispose();
      return var2;
   }

   public static BufferedImage flipHorizontal(BufferedImage image) {
      AffineTransform var1 = AffineTransform.getScaleInstance((double)-1, 1.0);
      var1.translate((double)(-image.getWidth(null)), 0.0);
      AffineTransformOp var2 = new AffineTransformOp(var1, 1);
      return var2.filter(image, null);
   }

   public static BufferedImage into128(BufferedImage base) {
      BufferedImage var1 = new BufferedImage(128, 128, base.getType());
      Graphics var2 = var1.getGraphics();
      var2.drawImage(base, 64 - base.getWidth() / 2, 64 - base.getHeight() / 2, base.getWidth(), base.getHeight(), null);
      var2.dispose();
      return var1;
   }

   public static BufferedImage intoSquare(BufferedImage base) {
      int var1 = Math.max(base.getWidth(), base.getHeight());
      int var2 = 1;

      while (Math.pow((double)2, (double)(var2 - 1)) < (double)var1) {
         var2++;
      }

      int var3 = (int)Math.pow((double)2, (double)var2);
      BufferedImage var4 = new BufferedImage(var3, var3, base.getType());
      Graphics var5 = var4.getGraphics();
      var5.drawImage(base, (var3 - base.getWidth()) / 2, (var3 - base.getHeight()) / 2, base.getWidth(), base.getHeight(), null);
      var5.dispose();
      return var4;
   }

   public static BufferedImage fillOutline(BufferedImage image, boolean outline) {
      return fillOutline(image, outline, false, false, 0);
   }

   public static BufferedImage fillOutline(BufferedImage image, boolean outline, boolean armor, boolean isCustomModel, int entry) {
      if (outline && entry != 2 && entry != 3 && entry != -1) {
         image = fillOutline(image, true, armor, isCustomModel);
      }

      return fillOutline(image, false, armor, isCustomModel);
   }

   public static BufferedImage fillOutline(BufferedImage image, boolean solid, boolean armor, boolean isCustomModel) {
      float var4 = isCustomModel ? 1.5892857F * 1.4408989F : (float)4;
      BufferedImage var5 = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
      Graphics var6 = var5.getGraphics();
      var6.drawImage(image, 0, 0, null);
      var6.dispose();
      int var7 = image.getWidth();
      int var8 = image.getHeight();

      for (int var9 = 0; var9 < image.getWidth(); var9++) {
         for (int var10 = 0; var10 < image.getHeight(); var10++) {
            int var11 = image.getRGB(var10, var9);
            if ((var11 >> 24 & 0xFF) == 0) {
               int var12 = getNonTransparentPixel(var10, var9, image);
               if (var12 != 65116) {
                  if (solid) {
                     if (armor
                        && !((float)var9 <= (float)var7 / var4)
                        && !((float)var9 >= (float)(var7 - 1) - (float)var7 / var4)
                        && !((float)var10 <= (float)var8 / var4)
                        && !((float)var10 >= (float)(var8 - 1) - (float)var8 / var4)) {
                        var12 = 0;
                     } else {
                        var12 = -16777216;
                     }
                  } else {
                     int var13 = var12 >> 16 & 0xFF;
                     int var14 = var12 >> 8 & 0xFF;
                     int var15 = var12 >> 0 & 0xFF;
                     var12 = 0 | (var13 & 0xFF) << 16 | (var14 & 0xFF) << 8 | var15 & 0xFF;
                  }

                  var5.setRGB(var10, var9, var12);
               }
            }
         }
      }

      return var5;
   }

   public static int getNonTransparentPixel(int x, int y, BufferedImage image) {
      if (x > 0) {
         int var3 = image.getRGB(x - 1, y);
         if ((var3 >> 24 & 0xFF) > 50) {
            return var3;
         }
      }

      if (x < image.getWidth() - 1) {
         int var4 = image.getRGB(x + 1, y);
         if ((var4 >> 24 & 0xFF) > 50) {
            return var4;
         }
      }

      if (y > 0) {
         int var5 = image.getRGB(x, y - 1);
         if ((var5 >> 24 & 0xFF) > 50) {
            return var5;
         }
      }

      if (y < image.getHeight() - 1) {
         int var6 = image.getRGB(x, y + 1);
         if ((var6 >> 24 & 0xFF) > 50) {
            return var6;
         }
      }

      if (x > 0 && y > 0) {
         int var7 = image.getRGB(x - 1, y - 1);
         if ((var7 >> 24 & 0xFF) > 50) {
            return var7;
         }
      }

      if (x > 0 && y < image.getHeight() - 1) {
         int var8 = image.getRGB(x - 1, y + 1);
         if ((var8 >> 24 & 0xFF) > 50) {
            return var8;
         }
      }

      if (x < image.getWidth() - 1 && y > 0) {
         int var9 = image.getRGB(x + 1, y - 1);
         if ((var9 >> 24 & 0xFF) > 50) {
            return var9;
         }
      }

      if (x < image.getWidth() - 1 && y < image.getHeight() - 1) {
         int var10 = image.getRGB(x + 1, y + 1);
         if ((var10 >> 24 & 0xFF) > 50) {
            return var10;
         }
      }

      return 65116;
   }

   public static BufferedImage trim(BufferedImage image) {
      int var1 = -1;
      int var2 = image.getWidth();
      int var3 = -1;
      int var4 = image.getHeight();
      boolean var5 = false;
      int var6 = 0;

      while (!var5) {
         var1++;

         for (int var7 = 0; var7 < image.getHeight(); var7++) {
            var6 = image.getRGB(var1, var7);
            if (var6 >> 24 != 0) {
               var5 = true;
            }
         }
      }

      var5 = false;

      while (!var5) {
         var2--;

         for (int var15 = 0; var15 < image.getHeight(); var15++) {
            var6 = image.getRGB(var2, var15);
            if (var6 >> 24 != 0) {
               var5 = true;
            }
         }
      }

      var5 = false;

      while (!var5) {
         var3++;

         for (int var16 = 0; var16 < image.getWidth(); var16++) {
            var6 = image.getRGB(var16, var3);
            if (var6 >> 24 != 0) {
               var5 = true;
            }
         }
      }

      var5 = false;

      while (!var5) {
         var4--;

         for (int var17 = 0; var17 < image.getWidth(); var17++) {
            var6 = image.getRGB(var17, var4);
            if (var6 >> 24 != 0) {
               var5 = true;
            }
         }
      }

      return image.getSubimage(var1, var3, var2 - var1 + 1, var4 - var3 + 1);
   }

   public static float percentageOfEdgePixelsThatAreSolid(BufferedImage image) {
      int var1 = image.getWidth() * 2 + image.getHeight() * 2 - 2;
      int var2 = 0;
      int var3 = 0;

      for (int var4 = 0; var4 < image.getHeight(); var4++) {
         var3 = image.getRGB(0, var4);
         if (var3 >> 24 != 0) {
            var2++;
         }

         var3 = image.getRGB(image.getWidth() - 1, var4);
         if (var3 >> 24 != 0) {
            var2++;
         }
      }

      for (int var9 = 1; var9 < image.getWidth() - 1; var9++) {
         var3 = image.getRGB(var9, 0);
         if (var3 >> 24 != 0) {
            var2++;
         }

         var3 = image.getRGB(var9, image.getHeight() - 1);
         if (var3 >> 24 != 0) {
            var2++;
         }
      }

      return (float)(var2 / var1);
   }
}
