package net.minecraft.client.renderer.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.IntBuffer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Mipmaps;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class TextureUtil {
   private static final Logger logger = LogManager.getLogger();
   private static final IntBuffer dataBuffer = GLAllocation.createDirectIntBuffer(4194304);
   public static final DynamicTexture missingTexture = new DynamicTexture(16, 16);
   public static final int[] missingTextureData = missingTexture.getTextureData();
   private static int field_147958_e = -1;
   private static int field_147956_f = -1;
   private static float field_152779_g = (float)-1;
   private static final int[] field_147957_g;

   public static int glGenTextures() {
      return GL11.glGenTextures();
   }

   public static void deleteTexture(int par1) {
      GL11.glDeleteTextures(par1);
   }

   public static int uploadTextureImage(int par0, BufferedImage par1BufferedImage) {
      return uploadTextureImageAllocate(par0, par1BufferedImage, false, false);
   }

   public static void uploadTexture(int par0, int[] par1ArrayOfInteger, int par2, int par3) {
      bindTexture(par0);
      uploadTextureSub(0, par1ArrayOfInteger, par2, par3, 0, 0, false, false, false);
   }

   public static int[][] generateMipmapData(int var0, int var1, int[][] var2) {
      int[][] var3 = new int[var0 + 1][];
      var3[0] = var2[0];
      if (var0 > 0) {
         boolean var4 = false;

         for (int var5 = 0; var5 < var2.length; var5++) {
            if (var2[0][var5] >> 24 == 0) {
               var4 = true;
               break;
            }
         }

         for (int var14 = 1; var14 <= var0; var14++) {
            if (var2[var14] != null) {
               var3[var14] = var2[var14];
            } else {
               int[] var6 = var3[var14 - 1];
               int[] var7 = new int[var6.length >> 2];
               int var8 = var1 >> var14;
               int var9 = var7.length / var8;
               int var10 = var8 << 1;

               for (int var11 = 0; var11 < var8; var11++) {
                  for (int var12 = 0; var12 < var9; var12++) {
                     int var13 = 2 * (var11 + var12 * var10);
                     var7[var11 + var12 * var8] = func_147943_a(var6[var13 + 0], var6[var13 + 1], var6[var13 + 0 + var10], var6[var13 + 1 + var10], var4);
                  }
               }

               var3[var14] = var7;
            }
         }
      }

      return var3;
   }

   private static int func_147943_a(int par1, int par2, int par3, int par4, boolean par5) {
      return Mipmaps.alphaBlend(par1, par2, par3, par4);
   }

   private static int func_147944_a(int par1, int par2, int par3, int par4, int par5) {
      float var5 = (float)Math.pow((double)((float)(par1 >> par5 & 0xFF) / (float)255), 1.7416667358742848 * 1.2631578F);
      float var6 = (float)Math.pow((double)((float)(par2 >> par5 & 0xFF) / (float)255), 10.536841981306964 * 0.20879121F);
      float var7 = (float)Math.pow((double)((float)(par3 >> par5 & 0xFF) / (float)255), 0.7446808F * 2.9542858300014467);
      float var8 = (float)Math.pow((double)((float)(par4 >> par5 & 0xFF) / (float)255), 0.8161290102893188 * 2.6956522F);
      float var9 = (float)Math.pow((double)(var5 + var6 + var7 + var8) * 0.5166666820645337 * 0.48387095F, 0.9191919185831624 * 0.4945055F);
      return (int)((double)var9 * (double)255);
   }

   public static void uploadTextureMipmap(int[][] var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6) {
      for (int var7 = 0; var7 < var0.length; var7++) {
         int[] var8 = var0[var7];
         uploadTextureSub(var7, var8, var1 >> var7, var2 >> var7, var3 >> var7, var4 >> var7, var5, var6, var0.length > 1);
      }
   }

   private static void uploadTextureSub(int var0, int[] var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7, boolean var8) {
      int var9 = 4194304 / var2;
      func_147954_b(var6, var8);
      setTextureClamped(var7);
      int var11 = 0;

      while (var11 < var2 * var3) {
         int var12 = var11 / var2;
         int var10 = Math.min(var9, var3 - var12);
         int var13 = var2 * var10;
         copyToBufferPos(var1, var11, var13);
         GL11.glTexSubImage2D(3553, var0, var4, var5 + var12, var2, var10, 32993, 33639, dataBuffer);
         var11 += var2 * var10;
      }
   }

   public static int uploadTextureImageAllocate(int par0, BufferedImage par1BufferedImage, boolean par2, boolean par3) {
      allocateTexture(par0, par1BufferedImage.getWidth(), par1BufferedImage.getHeight());
      return uploadTextureImageSub(par0, par1BufferedImage, 0, 0, par2, par3);
   }

   public static void allocateTexture(int par0, int par1, int par2) {
      allocateTextureImpl(par0, 0, par1, par2, 1.0F);
   }

   public static void allocateTextureImpl(int var0, int var1, int var2, int var3, float var4) {
      Class<TextureUtil> var5 = TextureUtil.class;
      synchronized (var5) {
         deleteTexture(var0);
         bindTexture(var0);
      }

      if (OpenGlHelper.anisotropicFilteringSupported) {
         GL11.glTexParameterf(3553, 34046, var4);
      }

      if (var1 > 0) {
         GL11.glTexParameteri(3553, 33085, var1);
         GL11.glTexParameterf(3553, 33082, 0.0F);
         GL11.glTexParameterf(3553, 33083, (float)var1);
         GL11.glTexParameterf(3553, 34049, 0.0F);
      }

      for (int var6 = 0; var6 <= var1; var6++) {
         GL11.glTexImage2D(3553, var6, 6408, var2 >> var6, var3 >> var6, 0, 32993, 33639, (IntBuffer)null);
      }
   }

   public static int uploadTextureImageSub(int par0, BufferedImage par1BufferedImage, int par2, int par3, boolean par4, boolean par5) {
      bindTexture(par0);
      uploadTextureImageSubImpl(par1BufferedImage, par2, par3, par4, par5);
      return par0;
   }

   private static void uploadTextureImageSubImpl(BufferedImage par0BufferedImage, int par1, int par2, boolean par3, boolean par4) {
      int var5 = par0BufferedImage.getWidth();
      int var6 = par0BufferedImage.getHeight();
      int var7 = 4194304 / var5;
      int[] var8 = new int[var7 * var5];
      setTextureBlurred(par3);
      setTextureClamped(par4);

      for (int var9 = 0; var9 < var5 * var6; var9 += var5 * var7) {
         int var10 = var9 / var5;
         int var11 = Math.min(var7, var6 - var10);
         int var12 = var5 * var11;
         par0BufferedImage.getRGB(0, var10, var5, var11, var8, 0, var5);
         copyToBuffer(var8, var12);
         GL11.glTexSubImage2D(3553, 0, par1, par2 + var10, var5, var11, 32993, 33639, dataBuffer);
      }
   }

   private static void setTextureClamped(boolean par0) {
      if (par0) {
         GL11.glTexParameteri(3553, 10242, 10496);
         GL11.glTexParameteri(3553, 10243, 10496);
      } else {
         GL11.glTexParameteri(3553, 10242, 10497);
         GL11.glTexParameteri(3553, 10243, 10497);
      }
   }

   private static void setTextureBlurred(boolean var0) {
      func_147954_b(var0, false);
   }

   public static void func_152777_a(boolean par1, boolean par2, float par3) {
      field_147958_e = GL11.glGetTexParameteri(3553, 10241);
      field_147956_f = GL11.glGetTexParameteri(3553, 10240);
      field_152779_g = GL11.glGetTexParameterf(3553, 34046);
      func_147954_b(par1, par2);
      func_152778_a(par3);
   }

   public static void func_147945_b() {
      if (field_147958_e >= 0 && field_147956_f >= 0 && field_152779_g >= 0.0F) {
         func_147952_b(field_147958_e, field_147956_f);
         func_152778_a(field_152779_g);
         field_152779_g = (float)-1;
         field_147958_e = -1;
         field_147956_f = -1;
      }
   }

   private static void func_147952_b(int par1, int par2) {
      GL11.glTexParameteri(3553, 10241, par1);
      GL11.glTexParameteri(3553, 10240, par2);
   }

   private static void func_152778_a(float par1) {
      GL11.glTexParameterf(3553, 34046, par1);
   }

   private static void func_147954_b(boolean par1, boolean par2) {
      if (par1) {
         GL11.glTexParameteri(3553, 10241, par2 ? 9987 : 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
      } else {
         GL11.glTexParameteri(3553, 10241, par2 ? 9986 : 9728);
         GL11.glTexParameteri(3553, 10240, 9728);
      }
   }

   private static void copyToBuffer(int[] par0ArrayOfInteger, int par1) {
      copyToBufferPos(par0ArrayOfInteger, 0, par1);
   }

   private static void copyToBufferPos(int[] par0ArrayOfInteger, int par1, int par2) {
      int[] var3 = par0ArrayOfInteger;
      if (Minecraft.getMinecraft().gameSettings.anaglyph) {
         var3 = updateAnaglyph(par0ArrayOfInteger);
      }

      ((Buffer)dataBuffer).clear();
      dataBuffer.put(var3, par1, par2);
      ((Buffer)dataBuffer).position(0).limit(par2);
   }

   public static void bindTexture(int par0) {
      GL11.glBindTexture(3553, par0);
   }

   public static int[] readImageData(IResourceManager par0ResourceManager, ResourceLocation par1ResourceLocation) throws IOException {
      BufferedImage var2 = ImageIO.read(par0ResourceManager.getResource(par1ResourceLocation).getInputStream());
      if (var2 == null) {
         return null;
      } else {
         int var3 = var2.getWidth();
         int var4 = var2.getHeight();
         int[] var5 = new int[var3 * var4];
         var2.getRGB(0, 0, var3, var4, var5, 0, var3);
         return var5;
      }
   }

   public static int[] updateAnaglyph(int[] par0ArrayOfInteger) {
      int[] var1 = new int[par0ArrayOfInteger.length];

      for (int var2 = 0; var2 < par0ArrayOfInteger.length; var2++) {
         int var3 = par0ArrayOfInteger[var2] >> 24 & 0xFF;
         int var4 = par0ArrayOfInteger[var2] >> 16 & 0xFF;
         int var5 = par0ArrayOfInteger[var2] >> 8 & 0xFF;
         int var6 = par0ArrayOfInteger[var2] & 0xFF;
         int var7 = (var4 * 30 + var5 * 59 + var6 * 11) / 100;
         int var8 = (var4 * 30 + var5 * 70) / 100;
         int var9 = (var4 * 30 + var6 * 70) / 100;
         var1[var2] = var3 << 24 | var7 << 16 | var8 << 8 | var9;
      }

      return var1;
   }

   public static int[] prepareAnisotropicData(int[] var0, int var1, int var2, int var3) {
      int var4 = var1 + 2 * var3;

      for (int var5 = var2 - 1; var5 >= 0; var5--) {
         int var6 = var5 * var1;
         int var7 = var3 + (var5 + var3) * var4;

         for (int var8 = 0; var8 < var3; var8 += var1) {
            int var9 = Math.min(var1, var3 - var8);
            System.arraycopy(var0, var6 + var1 - var9, var0, var7 - var8 - var9, var9);
         }

         System.arraycopy(var0, var6, var0, var7, var1);

         for (int var14 = 0; var14 < var3; var14 += var1) {
            System.arraycopy(var0, var6, var0, var7 + var1 + var14, Math.min(var1, var3 - var14));
         }
      }

      for (int var10 = 0; var10 < var3; var10 += var2) {
         int var12 = Math.min(var2, var3 - var10);
         System.arraycopy(var0, (var3 + var2 - var12) * var4, var0, (var3 - var10 - var12) * var4, var4 * var12);
      }

      for (int var11 = 0; var11 < var3; var11 += var2) {
         int var13 = Math.min(var2, var3 - var11);
         System.arraycopy(var0, var3 * var4, var0, (var2 + var3 + var11) * var4, var4 * var13);
      }

      return var0;
   }

   public static void func_147953_a(int[] par1, int par2, int par3) {
      int[] var3 = new int[par2];
      int var4 = par3 / 2;

      for (int var5 = 0; var5 < var4; var5++) {
         System.arraycopy(par1, var5 * par2, var3, 0, par2);
         System.arraycopy(par1, (par3 - 1 - var5) * par2, par1, var5 * par2, par2);
         System.arraycopy(var3, 0, par1, (par3 - 1 - var5) * par2, par2);
      }
   }

   static {
      int var0 = -16777216;
      int var1 = -524040;
      int[] var2 = new int[]{-524040, -524040, -524040, -524040, -524040, -524040, -524040, -524040};
      int[] var3 = new int[]{-16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216};
      int var4 = var2.length;

      for (int var5 = 0; var5 < 16; var5++) {
         System.arraycopy(var5 < var4 ? var2 : var3, 0, missingTextureData, 16 * var5, var4);
         System.arraycopy(var5 < var4 ? var3 : var2, 0, missingTextureData, 16 * var5 + var4, var4);
      }

      missingTexture.updateDynamicTexture();
      field_147957_g = new int[4];
   }
}
