package net.minecraft.src;

import java.awt.Dimension;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import net.minecraft.client.renderer.GLAllocation;
import org.lwjgl.opengl.GL11;

public class Mipmaps {
   private final String iconName;
   private final int width;
   private final int height;
   private final int[] data;
   private final boolean direct;
   private int[][] mipmapDatas;
   private IntBuffer[] mipmapBuffers;
   private Dimension[] mipmapDimensions;

   public Mipmaps(String iconName, int width, int height, int[] data, boolean direct) {
      this.iconName = iconName;
      this.width = width;
      this.height = height;
      this.data = data;
      this.direct = direct;
      this.mipmapDimensions = makeMipmapDimensions(width, height, iconName);
      this.mipmapDatas = generateMipMapData(data, width, height, this.mipmapDimensions);
      if (direct) {
         this.mipmapBuffers = makeMipmapBuffers(this.mipmapDimensions, this.mipmapDatas);
      }
   }

   public static Dimension[] makeMipmapDimensions(int width, int height, String iconName) {
      int var3 = TextureUtils.ceilPowerOfTwo(width);
      int var4 = TextureUtils.ceilPowerOfTwo(height);
      if (var3 == width && var4 == height) {
         ArrayList var5 = new ArrayList();
         int var6 = var3;
         int var7 = var4;

         while (true) {
            var6 /= 2;
            var7 /= 2;
            if (var6 <= 0 && var7 <= 0) {
               return (Dimension[])var5.toArray(new Dimension[var5.size()]);
            }

            if (var6 <= 0) {
               var6 = 1;
            }

            if (var7 <= 0) {
               var7 = 1;
            }

            int var8 = var6 * var7 * 4;
            Dimension var9 = new Dimension(var6, var7);
            var5.add(var9);
         }
      } else {
         Config.warn("Mipmaps not possible (power of 2 dimensions needed), texture: " + iconName + ", dim: " + width + "x" + height);
         return new Dimension[0];
      }
   }

   public static int[][] generateMipMapData(int[] data, int width, int height, Dimension[] mipmapDimensions) {
      int[] var4 = data;
      int var5 = width;
      boolean var6 = true;
      int[][] var7 = new int[mipmapDimensions.length][];

      for (int var8 = 0; var8 < mipmapDimensions.length; var8++) {
         Dimension var9 = mipmapDimensions[var8];
         int var10 = var9.width;
         int var11 = var9.height;
         int[] var12 = new int[var10 * var11];
         var7[var8] = var12;
         int var13 = var8 + 1;
         if (var6) {
            for (int var14 = 0; var14 < var10; var14++) {
               for (int var15 = 0; var15 < var11; var15++) {
                  int var16 = var4[var14 * 2 + 0 + (var15 * 2 + 0) * var5];
                  int var17 = var4[var14 * 2 + 1 + (var15 * 2 + 0) * var5];
                  int var18 = var4[var14 * 2 + 1 + (var15 * 2 + 1) * var5];
                  int var19 = var4[var14 * 2 + 0 + (var15 * 2 + 1) * var5];
                  int var20 = alphaBlend(var16, var17, var18, var19);
                  var12[var14 + var15 * var10] = var20;
               }
            }
         }

         var4 = var12;
         var5 = var10;
         if (var10 <= 1 || var11 <= 1) {
            var6 = false;
         }
      }

      return var7;
   }

   public static int alphaBlend(int c1, int c2, int c3, int c4) {
      int var4 = alphaBlend(c1, c2);
      int var5 = alphaBlend(c3, c4);
      return alphaBlend(var4, var5);
   }

   private static int alphaBlend(int c1, int c2) {
      int var2 = (c1 & 0xFF000000) >> 24 & 0xFF;
      int var3 = (c2 & 0xFF000000) >> 24 & 0xFF;
      int var4 = (var2 + var3) / 2;
      if (var2 == 0 && var3 == 0) {
         var2 = 1;
         var3 = 1;
      } else {
         if (var2 == 0) {
            c1 = c2;
            var4 /= 2;
         }

         if (var3 == 0) {
            c2 = c1;
            var4 /= 2;
         }
      }

      int var5 = (c1 >> 16 & 0xFF) * var2;
      int var6 = (c1 >> 8 & 0xFF) * var2;
      int var7 = (c1 & 0xFF) * var2;
      int var8 = (c2 >> 16 & 0xFF) * var3;
      int var9 = (c2 >> 8 & 0xFF) * var3;
      int var10 = (c2 & 0xFF) * var3;
      int var11 = (var5 + var8) / (var2 + var3);
      int var12 = (var6 + var9) / (var2 + var3);
      int var13 = (var7 + var10) / (var2 + var3);
      return var4 << 24 | var11 << 16 | var12 << 8 | var13;
   }

   private int averageColor(int i, int j) {
      int var3 = (i & 0xFF000000) >> 24 & 0xFF;
      int var4 = (j & 0xFF000000) >> 24 & 0xFF;
      return (var3 + var4 >> 1 << 24) + ((i & 16711422) + (j & 16711422) >> 1);
   }

   public static IntBuffer[] makeMipmapBuffers(Dimension[] mipmapDimensions, int[][] mipmapDatas) {
      if (mipmapDimensions == null) {
         return null;
      } else {
         IntBuffer[] var2 = new IntBuffer[mipmapDimensions.length];

         for (int var3 = 0; var3 < mipmapDimensions.length; var3++) {
            Dimension var4 = mipmapDimensions[var3];
            int var5 = var4.width * var4.height;
            IntBuffer var6 = GLAllocation.createDirectIntBuffer(var5);
            int[] var7 = mipmapDatas[var3];
            ((Buffer)var6).clear();
            var6.put(var7);
            ((Buffer)var6).clear();
            var2[var3] = var6;
         }

         return var2;
      }
   }

   public static void allocateMipmapTextures(int width, int height, String name) {
      Dimension[] var3 = makeMipmapDimensions(width, height, name);

      for (int var4 = 0; var4 < var3.length; var4++) {
         Dimension var5 = var3[var4];
         int var6 = var5.width;
         int var7 = var5.height;
         int var8 = var4 + 1;
         GL11.glTexImage2D(3553, var8, 6408, var6, var7, 0, 32993, 33639, (IntBuffer)null);
      }
   }
}
