package net.minecraft.src;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Properties;
import net.minecraft.client.renderer.GLAllocation;
import org.lwjgl.opengl.GL11;

public class TextureAnimation {
   private String srcTex = null;
   private String dstTex = null;
   private int dstTextId = -1;
   private int dstX = 0;
   private int dstY = 0;
   private int frameWidth = 0;
   private int frameHeight = 0;
   private TextureAnimationFrame[] frames = null;
   private int activeFrame = 0;
   private ByteBuffer imageData = null;

   public TextureAnimation(
      String texFrom, byte[] srcData, String texTo, int dstTexId, int dstX, int dstY, int frameWidth, int frameHeight, Properties props, int durDef
   ) {
      this.srcTex = texFrom;
      this.dstTex = texTo;
      this.dstTextId = dstTexId;
      this.dstX = dstX;
      this.dstY = dstY;
      this.frameWidth = frameWidth;
      this.frameHeight = frameHeight;
      int var11 = frameWidth * frameHeight * 4;
      if (srcData.length % var11 != 0) {
         Config.warn("Invalid animated texture length: " + srcData.length + ", frameWidth: " + frameHeight + ", frameHeight: " + frameHeight);
      }

      this.imageData = GLAllocation.createDirectByteBuffer(srcData.length);
      this.imageData.put(srcData);
      int var12 = srcData.length / var11;
      if (props.get("tile.0") != null) {
         for (int var13 = 0; props.get("tile." + var13) != null; var13++) {
            var12 = var13 + 1;
         }
      }

      String var21 = (String)props.get("duration");
      int var14 = Config.parseInt(var21, durDef);
      this.frames = new TextureAnimationFrame[var12];

      for (int var15 = 0; var15 < this.frames.length; var15++) {
         String var16 = (String)props.get("tile." + var15);
         int var17 = Config.parseInt(var16, var15);
         String var18 = (String)props.get("duration." + var15);
         int var19 = Config.parseInt(var18, var14);
         TextureAnimationFrame var20 = new TextureAnimationFrame(var17, var19);
         this.frames[var15] = var20;
      }
   }

   public boolean nextFrame() {
      if (this.frames.length <= 0) {
         return false;
      } else {
         if (this.activeFrame >= this.frames.length) {
            this.activeFrame = 0;
         }

         TextureAnimationFrame var1 = this.frames[this.activeFrame];
         var1.counter++;
         if (var1.counter < var1.duration) {
            return false;
         } else {
            var1.counter = 0;
            this.activeFrame++;
            if (this.activeFrame >= this.frames.length) {
               this.activeFrame = 0;
            }

            return true;
         }
      }
   }

   public int getActiveFrameIndex() {
      if (this.frames.length <= 0) {
         return 0;
      } else {
         if (this.activeFrame >= this.frames.length) {
            this.activeFrame = 0;
         }

         TextureAnimationFrame var1 = this.frames[this.activeFrame];
         return var1.index;
      }
   }

   public int getFrameCount() {
      return this.frames.length;
   }

   public boolean updateTexture() {
      if (!this.nextFrame()) {
         return false;
      } else {
         int var1 = this.frameWidth * this.frameHeight * 4;
         int var2 = this.getActiveFrameIndex();
         int var3 = var1 * var2;
         if (var3 + var1 > this.imageData.capacity()) {
            return false;
         } else {
            ((Buffer)this.imageData).position(var3);
            GL11.glBindTexture(3553, this.dstTextId);
            GL11.glTexSubImage2D(3553, 0, this.dstX, this.dstY, this.frameWidth, this.frameHeight, 6408, 5121, this.imageData);
            return true;
         }
      }
   }

   public String getSrcTex() {
      return this.srcTex;
   }

   public String getDstTex() {
      return this.dstTex;
   }

   public int getDstTextId() {
      return this.dstTextId;
   }
}
