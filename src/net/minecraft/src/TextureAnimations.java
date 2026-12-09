package net.minecraft.src;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;

public class TextureAnimations {
   private static TextureAnimation[] textureAnimations = null;

   public static void reset() {
      textureAnimations = null;
   }

   public static void update() {
      textureAnimations = null;
      IResourcePack[] var0 = Config.getResourcePacks();
      textureAnimations = getTextureAnimations(var0);
      if (Config.method_404()) {
         updateAnimations();
      }
   }

   public static void updateCustomAnimations() {
      if (textureAnimations != null && Config.method_404()) {
         updateAnimations();
      }
   }

   public static void updateAnimations() {
      if (textureAnimations != null) {
         for (int var0 = 0; var0 < textureAnimations.length; var0++) {
            TextureAnimation var1 = textureAnimations[var0];
            var1.updateTexture();
         }
      }
   }

   public static TextureAnimation[] getTextureAnimations(IResourcePack[] rps) {
      ArrayList var1 = new ArrayList();

      for (int var2 = 0; var2 < rps.length; var2++) {
         IResourcePack var3 = rps[var2];
         TextureAnimation[] var4 = getTextureAnimations(var3);
         if (var4 != null) {
            var1.addAll(Arrays.asList(var4));
         }
      }

      return (TextureAnimation[])var1.toArray(new TextureAnimation[var1.size()]);
   }

   public static TextureAnimation[] getTextureAnimations(IResourcePack rp) {
      String[] var1 = ResUtils.collectFiles(rp, "mcpatcher/anim", ".properties", null);
      if (var1.length <= 0) {
         return null;
      } else {
         ArrayList var2 = new ArrayList();

         for (int var3 = 0; var3 < var1.length; var3++) {
            String var4 = var1[var3];
            Config.dbg("Texture animation: " + var4);

            try {
               ResourceLocation var5 = new ResourceLocation(var4);
               InputStream var6 = rp.getInputStream(var5);
               Properties var7 = new Properties();
               var7.load(var6);
               TextureAnimation var8 = makeTextureAnimation(var7, var5);
               if (var8 != null) {
                  ResourceLocation var9 = new ResourceLocation(var8.getDstTex());
                  if (Config.getDefiningResourcePack(var9) != rp) {
                     Config.dbg("Skipped: " + var4 + ", target texture not loaded from same resource pack");
                  } else {
                     var2.add(var8);
                  }
               }
            } catch (FileNotFoundException var10) {
               Config.warn("File not found: " + var10.getMessage());
            } catch (IOException var11) {
               var11.printStackTrace();
            }
         }

         return (TextureAnimation[])var2.toArray(new TextureAnimation[var2.size()]);
      }
   }

   public static TextureAnimation makeTextureAnimation(Properties props, ResourceLocation propLoc) {
      String var2 = props.getProperty("from");
      String var3 = props.getProperty("to");
      int var4 = Config.parseInt(props.getProperty("x"), -1);
      int var5 = Config.parseInt(props.getProperty("y"), -1);
      int var6 = Config.parseInt(props.getProperty("w"), -1);
      int var7 = Config.parseInt(props.getProperty("h"), -1);
      if (var2 == null || var3 == null) {
         Config.warn("TextureAnimation: Source or target texture not specified");
         return null;
      } else if (var4 >= 0 && var5 >= 0 && var6 >= 0 && var7 >= 0) {
         var2 = var2.trim();
         var3 = var3.trim();
         String var8 = TextureUtils.getBasePath(propLoc.getResourcePath());
         var2 = TextureUtils.fixResourcePath(var2, var8);
         var3 = TextureUtils.fixResourcePath(var3, var8);
         byte[] var9 = getCustomTextureData(var2, var6);
         if (var9 == null) {
            Config.warn("TextureAnimation: Source texture not found: " + var3);
            return null;
         } else {
            ResourceLocation var10 = new ResourceLocation(var3);
            if (!Config.hasResource(var10)) {
               Config.warn("TextureAnimation: Target texture not found: " + var3);
               return null;
            } else {
               ITextureObject var11 = TextureUtils.getTexture(var10);
               if (var11 == null) {
                  Config.warn("TextureAnimation: Target texture not found: " + var10);
                  return null;
               } else {
                  int var12 = var11.getGlTextureId();
                  return new TextureAnimation(var2, var9, var3, var12, var4, var5, var6, var7, props, 1);
               }
            }
         }
      } else {
         Config.warn("TextureAnimation: Invalid coordinates");
         return null;
      }
   }

   public static byte[] getCustomTextureData(String imagePath, int tileWidth) {
      byte[] var2 = loadImage(imagePath, tileWidth);
      if (var2 == null) {
         var2 = loadImage("/anim" + imagePath, tileWidth);
      }

      return var2;
   }

   private static byte[] loadImage(String name, int targetWidth) {
      GameSettings var2 = Config.getGameSettings();

      try {
         ResourceLocation var3 = new ResourceLocation(name);
         InputStream var4 = Config.getResourceStream(var3);
         if (var4 == null) {
            return null;
         } else {
            BufferedImage var5 = readTextureImage(var4);
            var4.close();
            if (var5 == null) {
               return null;
            } else {
               if (targetWidth > 0 && var5.getWidth() != targetWidth) {
                  double var6 = (double)(var5.getHeight() / var5.getWidth());
                  int var8 = (int)((double)targetWidth * var6);
                  var5 = scaleBufferedImage(var5, targetWidth, var8);
               }

               int var20 = var5.getWidth();
               int var7 = var5.getHeight();
               int[] var21 = new int[var20 * var7];
               byte[] var9 = new byte[var20 * var7 * 4];
               var5.getRGB(0, 0, var20, var7, var21, 0, var20);

               for (int var10 = 0; var10 < var21.length; var10++) {
                  int var11 = var21[var10] >> 24 & 0xFF;
                  int var12 = var21[var10] >> 16 & 0xFF;
                  int var13 = var21[var10] >> 8 & 0xFF;
                  int var14 = var21[var10] & 0xFF;
                  if (var2 != null && var2.anaglyph) {
                     int var15 = (var12 * 30 + var13 * 59 + var14 * 11) / 100;
                     int var16 = (var12 * 30 + var13 * 70) / 100;
                     int var17 = (var12 * 30 + var14 * 70) / 100;
                     var12 = var15;
                     var13 = var16;
                     var14 = var17;
                  }

                  var9[var10 * 4 + 0] = (byte)var12;
                  var9[var10 * 4 + 1] = (byte)var13;
                  var9[var10 * 4 + 2] = (byte)var14;
                  var9[var10 * 4 + 3] = (byte)var11;
               }

               return var9;
            }
         }
      } catch (FileNotFoundException var18) {
         return null;
      } catch (Exception var19) {
         var19.printStackTrace();
         return null;
      }
   }

   private static BufferedImage readTextureImage(InputStream par1InputStream) throws IOException {
      BufferedImage var1 = ImageIO.read(par1InputStream);
      par1InputStream.close();
      return var1;
   }

   public static BufferedImage scaleBufferedImage(BufferedImage image, int width, int height) {
      BufferedImage var3 = new BufferedImage(width, height, 2);
      Graphics2D var4 = var3.createGraphics();
      var4.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      var4.drawImage(image, 0, 0, width, height, null);
      return var3;
   }
}
