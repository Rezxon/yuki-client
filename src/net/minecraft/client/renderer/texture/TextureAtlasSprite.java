package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationFrame;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Mipmaps;
import net.minecraft.util.IIcon;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TextureAtlasSprite implements IIcon {
   private final String iconName;
   public List framesTextureData = Lists.newArrayList();
   private AnimationMetadataSection animationMetadata;
   public boolean rotated;
   private boolean rotated_2;
   public int originX;
   public int originY;
   public int width;
   public int height;
   private float field_569;
   private float field_570;
   private float field_571;
   private float field_572;
   public int frameCounter;
   public int tickCounter;
   private int indexInMap = -1;
   public float field_573;
   public float minU;
   public int sheetHeight;
   public int sheetWidth;
   private boolean mipmapActive = false;
   public int uploadedOwnFrameIndex = -1;
   private int glOwnTextureId = -1;
   private int uploadedFrameIndex = -1;
   public IntBuffer[] frameBuffers;
   public Mipmaps[] frameMipmaps;
   private boolean useAnisotropicFiltering = false;

   public TextureAtlasSprite(String par1Str) {
      this.iconName = par1Str;
   }

   public void initSprite(int par1, int par2, int par3, int par4, boolean par5) {
      this.originX = par3;
      this.originY = par4;
      this.rotated = par5;
      float var6 = (float)(0.007333333111140465 * 1.3636364F / (double)par1);
      float var7 = (float)(0.005571428408945095 * 1.7948718F / (double)par2);
      this.field_569 = (float)par3 / (float)((double)par1) + var6;
      this.field_570 = (float)(par3 + this.width) / (float)((double)par1) - var6;
      this.field_571 = (float)par4 / (float)par2 + var7;
      this.field_572 = (float)(par4 + this.height) / (float)par2 - var7;
      if (this.rotated_2) {
         float var8 = (float)8 / (float)par1;
         float var9 = (float)8 / (float)par2;
         this.field_569 += var8;
         this.field_570 -= var8;
         this.field_571 += var9;
         this.field_572 -= var9;
      }

      this.field_573 = Math.min(this.field_569, this.field_570);
      this.minU = Math.min(this.field_571, this.field_572);
   }

   public void copyFrom(TextureAtlasSprite par1TextureAtlasSprite) {
      this.originX = par1TextureAtlasSprite.originX;
      this.originY = par1TextureAtlasSprite.originY;
      this.width = par1TextureAtlasSprite.width;
      this.height = par1TextureAtlasSprite.height;
      this.rotated = par1TextureAtlasSprite.rotated;
      this.field_569 = par1TextureAtlasSprite.field_569;
      this.field_570 = par1TextureAtlasSprite.field_570;
      this.field_571 = par1TextureAtlasSprite.field_571;
      this.field_572 = par1TextureAtlasSprite.field_572;
      this.field_573 = Math.min(this.field_569, this.field_570);
      this.minU = Math.min(this.field_571, this.field_572);
   }

   public int getOriginX() {
      return this.originX;
   }

   public int getOriginY() {
      return this.originY;
   }

   @Override
   public int getIconWidth() {
      return this.width;
   }

   @Override
   public int getIconHeight() {
      return this.height;
   }

   @Override
   public float method_313() {
      return this.field_569;
   }

   @Override
   public float method_311() {
      return this.field_570;
   }

   @Override
   public float getInterpolatedU(double var1) {
      float var3 = this.field_570 - this.field_569;
      return this.field_569 + var3 * (float)var1 / (float)16;
   }

   @Override
   public float method_310() {
      return this.field_571;
   }

   @Override
   public float method_312() {
      return this.field_572;
   }

   @Override
   public float getInterpolatedV(double var1) {
      float var3 = this.field_572 - this.field_571;
      return this.field_571 + var3 * ((float)var1 / (float)16);
   }

   @Override
   public String getIconName() {
      return this.iconName;
   }

   public void updateAnimation() {
      this.tickCounter++;
      if (this.tickCounter >= this.animationMetadata.getFrameTimeSingle(this.frameCounter)) {
         int var1 = this.animationMetadata.getFrameIndex(this.frameCounter);
         int var2 = this.animationMetadata.getFrameCount() == 0 ? this.framesTextureData.size() : this.animationMetadata.getFrameCount();
         this.frameCounter = (this.frameCounter + 1) % var2;
         this.tickCounter = 0;
         int var3 = this.animationMetadata.getFrameIndex(this.frameCounter);
         if (var1 != var3 && var3 >= 0 && var3 < this.framesTextureData.size()) {
            TextureUtil.uploadTextureMipmap((int[][])this.framesTextureData.get(var3), this.width, this.height, this.originX, this.originY, false, false);
            this.glOwnTextureId = var3;
         }
      }
   }

   public int[][] getFrameTextureData(int var1) {
      return (int[][])this.framesTextureData.get(var1);
   }

   public int getFrameCount() {
      return this.framesTextureData.size();
   }

   public void setIconWidth(int par1) {
      this.width = par1;
   }

   public void setIconHeight(int par1) {
      this.height = par1;
   }

   public void loadSprite(BufferedImage[] var1, AnimationMetadataSection var2, boolean var3) {
      this.resetSprite();
      this.rotated_2 = var3;
      int var4 = var1[0].getWidth();
      int var5 = var1[0].getHeight();
      this.width = var4;
      this.height = var5;
      if (var3) {
         this.width += 16;
         this.height += 16;
      }

      int[][] var6 = new int[var1.length][];

      for (int var7 = 0; var7 < var1.length; var7++) {
         BufferedImage var8 = var1[var7];
         if (var8 != null) {
            if (var7 > 0 && (var8.getWidth() != var4 >> var7 || var8.getHeight() != var5 >> var7)) {
               throw new RuntimeException(
                  String.format(
                     "Unable to load miplevel: %d, image is size: %dx%d, expected %dx%d", var7, var8.getWidth(), var8.getHeight(), var4 >> var7, var5 >> var7
                  )
               );
            }

            var6[var7] = new int[var8.getWidth() * var8.getHeight()];
            var8.getRGB(0, 0, var8.getWidth(), var8.getHeight(), var6[var7], 0, var8.getWidth());
         }
      }

      if (var2 == null) {
         if (var5 != var4) {
            throw new RuntimeException("broken aspect ratio and not an animation");
         }

         this.fixTransparentPixels(var6);
         this.framesTextureData.add(this.prepareAnisotropicFiltering(var6, var4, var5));
      } else {
         int var12 = var5 / var4;
         int var13 = var4;
         int var9 = var4;
         this.height = this.width;
         if (var2.getFrameCount() > 0) {
            for (int var10 : (Iterable<Integer>)(Iterable)var2.getFrameIndexSet()) {
               if (var10 >= var12) {
                  throw new RuntimeException("invalid frameindex " + var10);
               }

               this.allocateFrameTextureData(var10);
               this.framesTextureData.set(var10, this.prepareAnisotropicFiltering(getFrameTextureData(var6, var13, var9, var10), var13, var9));
            }

            this.animationMetadata = var2;
         } else {
            ArrayList var15 = Lists.newArrayList();

            for (int var14 = 0; var14 < var12; var14++) {
               this.framesTextureData.add(this.prepareAnisotropicFiltering(getFrameTextureData(var6, var13, var9, var14), var13, var9));
               var15.add(new AnimationFrame(var14, -1));
            }

            this.animationMetadata = new AnimationMetadataSection(var15, this.width, this.height, var2.getFrameTime());
         }
      }
   }

   public void generateMipmaps(int var1) {
      ArrayList var2 = Lists.newArrayList();

      for (int var3 = 0; var3 < this.framesTextureData.size(); var3++) {
         final int[][] var4 = (int[][])this.framesTextureData.get(var3);
         if (var4 != null) {
            try {
               var2.add(TextureUtil.generateMipmapData(var1, this.width, var4));
            } catch (Throwable var8) {
               CrashReport var6 = CrashReport.makeCrashReport(var8, "Generating mipmaps for frame");
               CrashReportCategory var7 = var6.makeCategory("Frame being iterated");
               var7.addCrashSection("Frame index", var3);
               var7.addCrashSectionCallable("Frame sizes", new Callable() {
                  public String call() {
                     StringBuilder var1 = new StringBuilder();

                     for (int[] var5 : var4) {
                        if (var1.length() > 0) {
                           var1.append(", ");
                        }

                        var1.append(var5 == null ? "null" : var5.length);
                     }

                     return var1.toString();
                  }
               });
               throw new ReportedException(var6);
            }
         }
      }

      this.setFramesTextureData(var2);
   }

   private void fixTransparentPixels(int[][] var1) {
      int[] var2 = var1[0];
      int var3 = 0;
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;

      for (int var7 = 0; var7 < var2.length; var7++) {
         if ((var2[var7] & 0xFF000000) != 0) {
            var4 += var2[var7] >> 16 & 0xFF;
            var5 += var2[var7] >> 8 & 0xFF;
            var6 += var2[var7] >> 0 & 0xFF;
            var3++;
         }
      }

      if (var3 != 0) {
         var4 /= var3;
         var5 /= var3;
         var6 /= var3;

         for (int var11 = 0; var11 < var2.length; var11++) {
            if ((var2[var11] & 0xFF000000) == 0) {
               var2[var11] = var4 << 16 | var5 << 8 | var6;
            }
         }
      }
   }

   private int[][] prepareAnisotropicFiltering(int[][] var1, int var2, int var3) {
      if (!this.rotated_2) {
         return var1;
      } else {
         int[][] var4 = new int[var1.length][];

         for (int var5 = 0; var5 < var1.length; var5++) {
            int[] var6 = var1[var5];
            if (var6 != null) {
               int[] var7 = new int[(var2 + 16 >> var5) * (var3 + 16 >> var5)];
               System.arraycopy(var6, 0, var7, 0, var6.length);
               var4[var5] = TextureUtil.prepareAnisotropicData(var7, var2 >> var5, var3 >> var5, 8 >> var5);
            }
         }

         return var4;
      }
   }

   private void allocateFrameTextureData(int par1) {
      if (this.framesTextureData.size() <= par1) {
         for (int var2 = this.framesTextureData.size(); var2 <= par1; var2++) {
            this.framesTextureData.add(null);
         }
      }
   }

   private static int[][] getFrameTextureData(int[][] var0, int var1, int var2, int var3) {
      int[][] var4 = new int[var0.length][];

      for (int var5 = 0; var5 < var0.length; var5++) {
         int[] var6 = var0[var5];
         if (var6 != null) {
            var4[var5] = new int[(var1 >> var5) * (var2 >> var5)];
            System.arraycopy(var6, var3 * var4[var5].length, var4[var5], 0, var4[var5].length);
         }
      }

      return var4;
   }

   public void clearFramesTextureData() {
      this.framesTextureData.clear();
   }

   public boolean hasAnimationMetadata() {
      return this.animationMetadata != null;
   }

   public void setFramesTextureData(List par1List) {
      this.framesTextureData = par1List;

      for (int var2 = 0; var2 < this.framesTextureData.size(); var2++) {
         int[][] var3 = (int[][])this.framesTextureData.get(var2);
         if (var3 != null && !this.iconName.startsWith("leaves_")) {
            for (int var4 = 0; var4 < var3.length; var4++) {
               int[] var5 = var3[var4];
               if (var5 != null) {
                  this.fixTransparentColor(var5);
               }
            }
         }
      }
   }

   private void resetSprite() {
      this.animationMetadata = null;
      this.setFramesTextureData(Lists.newArrayList());
      this.frameCounter = 0;
      this.tickCounter = 0;
      this.deleteOwnTexture();
      this.glOwnTextureId = -1;
      this.uploadedFrameIndex = -1;
      this.frameBuffers = null;
      this.frameMipmaps = null;
   }

   @Override
   public String toString() {
      return "TextureAtlasSprite{name='"
         + this.iconName
         + '\''
         + ", frameCount="
         + this.framesTextureData.size()
         + ", rotated="
         + this.rotated
         + ", x="
         + this.originX
         + ", y="
         + this.originY
         + ", height="
         + this.height
         + ", width="
         + this.width
         + ", u0="
         + this.field_569
         + ", u1="
         + this.field_570
         + ", v0="
         + this.field_571
         + ", v1="
         + this.field_572
         + '}';
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public int getIndexInMap() {
      return this.indexInMap;
   }

   public void setIconHeight_2(int var1) {
      this.indexInMap = var1;
   }

   public void setMipmapActive(boolean mipmapActive) {
      this.mipmapActive = mipmapActive;
      this.frameMipmaps = null;
   }

   public void uploadFrameTexture() {
      this.method_644(this.frameCounter, this.originX, this.originY);
   }

   public void method_644(int var1, int var2, int var3) {
   }

   private void method_642(int var1, int var2, int var3) {
   }

   public void bindOwnTexture() {
   }

   public void bindUploadOwnTexture() {
      this.bindOwnTexture();
      this.method_644(this.frameCounter, 0, 0);
   }

   public void uploadOwnAnimation() {
      if (this.glOwnTextureId != this.uploadedFrameIndex) {
         TextureUtil.bindTexture(this.uploadedOwnFrameIndex);
         this.method_644(this.glOwnTextureId, 0, 0);
         this.uploadedFrameIndex = this.glOwnTextureId;
      }
   }

   public void deleteOwnTexture() {
      if (this.uploadedOwnFrameIndex >= 0) {
         GL11.glDeleteTextures(this.uploadedOwnFrameIndex);
         this.uploadedOwnFrameIndex = -1;
      }
   }

   private void fixTransparentColor(int[] data) {
      long var2 = 0L;
      long var4 = 0L;
      long var6 = 0L;
      long var8 = 0L;

      for (int var10 = 0; var10 < data.length; var10++) {
         int var11 = data[var10];
         int var12 = var11 >> 24 & 0xFF;
         if (var12 >= 16) {
            int var13 = var11 >> 16 & 0xFF;
            int var14 = var11 >> 8 & 0xFF;
            int var15 = var11 & 0xFF;
            var2 += (long)var13;
            var4 += (long)var14;
            var6 += (long)var15;
            var8++;
         }
      }

      if (var8 > 0L) {
         int var17 = (int)(var2 / var8);
         int var18 = (int)(var4 / var8);
         int var19 = (int)(var6 / var8);
         int var20 = var17 << 16 | var18 << 8 | var19;

         for (int var21 = 0; var21 < data.length; var21++) {
            int var22 = data[var21];
            int var16 = var22 >> 24 & 0xFF;
            if (var16 <= 16) {
               data[var21] = var20;
            }
         }
      }
   }

   public boolean hasCustomLoader_2(IResourceManager manager, ResourceLocation location) {
      return false;
   }

   public boolean load_2(IResourceManager manager, ResourceLocation location) {
      return true;
   }

   public boolean isUseAnisotropicFiltering() {
      return this.useAnisotropicFiltering;
   }

   public void setUseAnisotropicFiltering(boolean var1) {
      this.useAnisotropicFiltering = var1;
   }
}
