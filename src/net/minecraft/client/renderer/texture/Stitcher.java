package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.StitcherException;
import net.minecraft.util.MathHelper;

public class Stitcher {
   private final int mipmapLevelStitcher;
   private final Set setStitchHolders = new HashSet(256);
   private final List stitchSlots = new ArrayList(256);
   private int currentWidth;
   private int currentHeight;
   private final int maxWidth;
   private final int maxHeight;
   private final boolean forcePowerOf2;
   private final int maxTileDimension;

   public Stitcher(int par1, int par2, boolean par3, int par4, int par5) {
      this.mipmapLevelStitcher = par5;
      this.maxWidth = par1;
      this.maxHeight = par2;
      this.forcePowerOf2 = par3;
      this.maxTileDimension = par4;
   }

   public int getCurrentWidth() {
      return this.currentWidth;
   }

   public int getCurrentHeight() {
      return this.currentHeight;
   }

   public void addSprite(TextureAtlasSprite par1TextureAtlasSprite) {
      Stitcher.Holder var2 = new Stitcher.Holder(par1TextureAtlasSprite, this.mipmapLevelStitcher);
      if (this.maxTileDimension > 0) {
         var2.setNewDimension(this.maxTileDimension);
      }

      this.setStitchHolders.add(var2);
   }

   public void doStitch() {
      Stitcher.Holder[] var1 = (Holder[])this.setStitchHolders.toArray(new Stitcher.Holder[this.setStitchHolders.size()]);
      Arrays.sort((Object[])var1);

      for (Stitcher.Holder var5 : var1) {
         if (!this.allocateSlot(var5)) {
            String var6 = String.format(
               "Unable to fit: %s, size: %dx%d, atlas: %dx%d, atlasMax: %dx%d - Maybe try a lower resolution resourcepack?",
               var5.getAtlasSprite().getIconName(),
               var5.getAtlasSprite().getIconWidth(),
               var5.getAtlasSprite().getIconHeight(),
               this.currentWidth,
               this.currentHeight,
               this.maxWidth,
               this.maxHeight
            );
            throw new StitcherException(var5, var6);
         }
      }

      if (this.forcePowerOf2) {
         this.currentWidth = MathHelper.roundUpToPowerOfTwo(this.currentWidth);
         this.currentHeight = MathHelper.roundUpToPowerOfTwo(this.currentHeight);
      }
   }

   public List getStichSlots() {
      ArrayList var1 = Lists.newArrayList();

      for (Stitcher.Slot var3 : (Iterable<Stitcher.Slot>)(Iterable)this.stitchSlots) {
         var3.getAllStitchSlots(var1);
      }

      ArrayList var8 = Lists.newArrayList();

      for (Stitcher.Slot var5 : (Iterable<Stitcher.Slot>)(Iterable)var1) {
         Stitcher.Holder var6 = var5.getStitchHolder();
         TextureAtlasSprite var7 = var6.getAtlasSprite();
         var7.initSprite(this.currentWidth, this.currentHeight, var5.getOriginX(), var5.getOriginY(), var6.isRotated());
         var8.add(var7);
      }

      return var8;
   }

   private static int getMipmapDimension(int var0, int var1) {
      return (var0 >> var1) + ((var0 & (1 << var1) - 1) == 0 ? 0 : 1) << var1;
   }

   private boolean allocateSlot(Stitcher.Holder par1StitchHolder) {
      for (int var2 = 0; var2 < this.stitchSlots.size(); var2++) {
         if (((Stitcher.Slot)this.stitchSlots.get(var2)).addSlot(par1StitchHolder)) {
            return true;
         }

         par1StitchHolder.rotate();
         if (((Stitcher.Slot)this.stitchSlots.get(var2)).addSlot(par1StitchHolder)) {
            return true;
         }

         par1StitchHolder.rotate();
      }

      return this.expandAndAllocateSlot(par1StitchHolder);
   }

   private boolean expandAndAllocateSlot(Stitcher.Holder par1StitchHolder) {
      int var2 = Math.min(par1StitchHolder.getWidth(), par1StitchHolder.getHeight());
      boolean var3 = this.currentWidth == 0 && this.currentHeight == 0;
      boolean var4;
      if (this.forcePowerOf2) {
         int var5 = MathHelper.roundUpToPowerOfTwo(this.currentWidth);
         int var6 = MathHelper.roundUpToPowerOfTwo(this.currentHeight);
         int var7 = MathHelper.roundUpToPowerOfTwo(this.currentWidth + var2);
         int var8 = MathHelper.roundUpToPowerOfTwo(this.currentHeight + var2);
         boolean var9 = var7 <= this.maxWidth;
         boolean var10 = var8 <= this.maxHeight;
         if (!var9 && !var10) {
            return false;
         }

         boolean var11 = var5 != var7;
         boolean var12 = var6 != var8;
         if (var11 ^ var12) {
            var4 = !var11;
         } else {
            var4 = var9 && var5 <= var6;
         }
      } else {
         boolean var14 = this.currentWidth + var2 <= this.maxWidth;
         boolean var16 = this.currentHeight + var2 <= this.maxHeight;
         if (!var14 && !var16) {
            return false;
         }

         var4 = var14 && (var3 || this.currentWidth <= this.currentHeight);
      }

      int var13 = Math.max(par1StitchHolder.getWidth(), par1StitchHolder.getHeight());
      if (MathHelper.roundUpToPowerOfTwo((!var4 ? this.currentHeight : this.currentWidth) + var13) > (!var4 ? this.maxHeight : this.maxWidth)) {
         return false;
      } else {
         Stitcher.Slot var15;
         if (var4) {
            if (par1StitchHolder.getWidth() > par1StitchHolder.getHeight()) {
               par1StitchHolder.rotate();
            }

            if (this.currentHeight == 0) {
               this.currentHeight = par1StitchHolder.getHeight();
            }

            var15 = new Stitcher.Slot(this.currentWidth, 0, par1StitchHolder.getWidth(), this.currentHeight);
            this.currentWidth = this.currentWidth + par1StitchHolder.getWidth();
         } else {
            var15 = new Stitcher.Slot(0, this.currentHeight, this.currentWidth, par1StitchHolder.getHeight());
            this.currentHeight = this.currentHeight + par1StitchHolder.getHeight();
         }

         var15.addSlot(par1StitchHolder);
         this.stitchSlots.add(var15);
         return true;
      }
   }

   public static class Holder implements Comparable {
      private final TextureAtlasSprite theTexture;
      private final int width;
      private final int height;
      private final int mipmapLevelHolder;
      private boolean rotated;
      private float scaleFactor = 1.0F;

      public Holder(TextureAtlasSprite par1, int par2) {
         this.theTexture = par1;
         this.width = par1.getIconWidth();
         this.height = par1.getIconHeight();
         this.mipmapLevelHolder = par2;
         this.rotated = Stitcher.getMipmapDimension(this.height, par2) > Stitcher.getMipmapDimension(this.width, par2);
      }

      public TextureAtlasSprite getAtlasSprite() {
         return this.theTexture;
      }

      public int getWidth() {
         return this.rotated
            ? Stitcher.getMipmapDimension((int)((float)this.height * this.scaleFactor), this.mipmapLevelHolder)
            : Stitcher.getMipmapDimension((int)((float)this.width * this.scaleFactor), this.mipmapLevelHolder);
      }

      public int getHeight() {
         return this.rotated
            ? Stitcher.getMipmapDimension((int)((float)this.width * this.scaleFactor), this.mipmapLevelHolder)
            : Stitcher.getMipmapDimension((int)((float)this.height * this.scaleFactor), this.mipmapLevelHolder);
      }

      public void rotate() {
         this.rotated = !this.rotated;
      }

      public boolean isRotated() {
         return this.rotated;
      }

      public void setNewDimension(int par1) {
         if (this.width > par1 && this.height > par1) {
            this.scaleFactor = (float)par1 / (float)Math.min(this.width, this.height);
         }
      }

      @Override
      public String toString() {
         return "Holder{width=" + this.width + ", height=" + this.height + '}';
      }

      public int compareTo(Stitcher.Holder par1Obj) {
         int var2;
         if (this.getHeight() == par1Obj.getHeight()) {
            if (this.getWidth() == par1Obj.getWidth()) {
               if (this.theTexture.getIconName() == null) {
                  return par1Obj.theTexture.getIconName() == null ? 0 : -1;
               }

               return this.theTexture.getIconName().compareTo(par1Obj.theTexture.getIconName());
            }

            var2 = this.getWidth() < par1Obj.getWidth() ? 1 : -1;
         } else {
            var2 = this.getHeight() < par1Obj.getHeight() ? 1 : -1;
         }

         return var2;
      }

      @Override
      public int compareTo(Object par1Obj) {
         return this.compareTo((Stitcher.Holder)par1Obj);
      }
   }

   public static class Slot {
      private final int originX;
      private final int originY;
      private final int width;
      private final int height;
      private List subSlots;
      private Stitcher.Holder holder;

      public Slot(int par1, int par2, int par3, int par4) {
         this.originX = par1;
         this.originY = par2;
         this.width = par3;
         this.height = par4;
      }

      public Stitcher.Holder getStitchHolder() {
         return this.holder;
      }

      public int getOriginX() {
         return this.originX;
      }

      public int getOriginY() {
         return this.originY;
      }

      public boolean addSlot(Stitcher.Holder par1StitchHolder) {
         if (this.holder != null) {
            return false;
         } else {
            int var2 = par1StitchHolder.getWidth();
            int var3 = par1StitchHolder.getHeight();
            if (var2 <= this.width && var3 <= this.height) {
               if (var2 == this.width && var3 == this.height) {
                  this.holder = par1StitchHolder;
                  return true;
               } else {
                  if (this.subSlots == null) {
                     this.subSlots = new ArrayList(1);
                     this.subSlots.add(new Stitcher.Slot(this.originX, this.originY, var2, var3));
                     int var4 = this.width - var2;
                     int var5 = this.height - var3;
                     if (var5 > 0 && var4 > 0) {
                        int var6 = Math.max(this.height, var4);
                        int var7 = Math.max(this.width, var5);
                        if (var6 >= var7) {
                           this.subSlots.add(new Stitcher.Slot(this.originX, this.originY + var3, var2, var5));
                           this.subSlots.add(new Stitcher.Slot(this.originX + var2, this.originY, var4, this.height));
                        } else {
                           this.subSlots.add(new Stitcher.Slot(this.originX + var2, this.originY, var4, var3));
                           this.subSlots.add(new Stitcher.Slot(this.originX, this.originY + var3, this.width, var5));
                        }
                     } else if (var4 == 0) {
                        this.subSlots.add(new Stitcher.Slot(this.originX, this.originY + var3, var2, var5));
                     } else if (var5 == 0) {
                        this.subSlots.add(new Stitcher.Slot(this.originX + var2, this.originY, var4, var3));
                     }
                  }

                  for (Stitcher.Slot var9 : (Iterable<Stitcher.Slot>)(Iterable)this.subSlots) {
                     if (var9.addSlot(par1StitchHolder)) {
                        return true;
                     }
                  }

                  return false;
               }
            } else {
               return false;
            }
         }
      }

      public void getAllStitchSlots(List par1List) {
         if (this.holder != null) {
            par1List.add(this);
         } else if (this.subSlots != null) {
            for (Stitcher.Slot var3 : (Iterable<Stitcher.Slot>)(Iterable)this.subSlots) {
               var3.getAllStitchSlots(par1List);
            }
         }
      }

      @Override
      public String toString() {
         return "Slot{originX="
            + this.originX
            + ", originY="
            + this.originY
            + ", width="
            + this.width
            + ", height="
            + this.height
            + ", texture="
            + this.holder
            + ", subSlots="
            + this.subSlots
            + '}';
      }
   }
}
