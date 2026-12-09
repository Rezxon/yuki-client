package net.minecraft.client.renderer;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.image.ImageObserver;

public class ImageBufferDownload implements IImageBuffer {
   private int[] imageData;
   private int imageWidth;
   private int imageHeight;

   @Override
   public BufferedImage parseUserSkin(BufferedImage par1BufferedImage) {
      if (par1BufferedImage == null) {
         return null;
      } else {
         this.imageWidth = 64;
         this.imageHeight = 32;
         int var2 = par1BufferedImage.getWidth();
         int var3 = par1BufferedImage.getHeight();
         if (var2 != 64 || var3 != 32 && var3 != 64) {
            while (this.imageWidth < var2 || this.imageHeight < var3) {
               this.imageWidth *= 2;
               this.imageHeight *= 2;
            }
         }

         BufferedImage var4 = new BufferedImage(this.imageWidth, this.imageHeight, 2);
         Graphics var5 = var4.getGraphics();
         var5.drawImage(par1BufferedImage, 0, 0, (ImageObserver)null);
         var5.dispose();
         this.imageData = ((DataBufferInt)var4.getRaster().getDataBuffer()).getData();
         int var6 = this.imageWidth;
         int var7 = this.imageHeight;
         this.setAreaOpaque(0, 0, var6 / 2, var7 / 2);
         this.setAreaTransparent(var6 / 2, 0, var6, var7);
         this.setAreaOpaque(0, var7 / 2, var6, var7);
         return var4;
      }
   }

   @Override
   public void func_152634_a() {
   }

   private void setAreaTransparent(int par1, int par2, int par3, int par4) {
      if (!this.hasTransparency(par1, par2, par3, par4)) {
         for (int var5 = par1; var5 < par3; var5++) {
            for (int var6 = par2; var6 < par4; var6++) {
               this.imageData[var5 + var6 * this.imageWidth] = this.imageData[var5 + var6 * this.imageWidth] & 16777215;
            }
         }
      }
   }

   private void setAreaOpaque(int par1, int par2, int par3, int par4) {
      for (int var5 = par1; var5 < par3; var5++) {
         for (int var6 = par2; var6 < par4; var6++) {
            this.imageData[var5 + var6 * this.imageWidth] = this.imageData[var5 + var6 * this.imageWidth] | 0xFF000000;
         }
      }
   }

   private boolean hasTransparency(int par1, int par2, int par3, int par4) {
      for (int var5 = par1; var5 < par3; var5++) {
         for (int var6 = par2; var6 < par4; var6++) {
            int var7 = this.imageData[var5 + var6 * this.imageWidth];
            if ((var7 >> 24 & 0xFF) < 128) {
               return true;
            }
         }
      }

      return false;
   }
}
