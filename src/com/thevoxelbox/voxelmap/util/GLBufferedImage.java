package com.thevoxelbox.voxelmap.util;

import com.thevoxelbox.voxelmap.MapSettingsManager;
import com.thevoxelbox.voxelmap.interfaces.AbstractVoxelMap;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.lwjgl.opengl.GL11;

public class GLBufferedImage extends BufferedImage {
   private ByteBuffer buffer;
   public byte[] bytes;
   public int index = 0;
   private Object bufferLock = new Object();

   public GLBufferedImage(int width, int height, int imageType) {
      super(width, height, imageType);
      this.bytes = ((DataBufferByte)this.getRaster().getDataBuffer()).getData();
      this.buffer = ByteBuffer.allocateDirect(this.bytes.length).order(ByteOrder.nativeOrder());
   }

   public void baleet() {
      if (this.index != 0) {
         GL11.glDeleteTextures(this.index);
      }
   }

   public void write() {
      if (this.index != 0) {
         GL11.glDeleteTextures(this.index);
      } else {
         this.index = GL11.glGenTextures();
      }

      ((Buffer)this.buffer).clear();
      synchronized (this.bufferLock) {
         this.buffer.put(this.bytes);
      }

      ((Buffer)this.buffer).position(0).limit(this.bytes.length);
      if (!GLUtils.hasAlphaBits && !GLUtils.fboEnabled) {
         if (MapSettingsManager.instance.field_637) {
            for (int var4 = 0; var4 < this.getWidth(); var4++) {
               this.buffer.put(var4 * 4 + 3, (byte)0);
               this.buffer.put(var4 * this.getWidth() * 4 + 3, (byte)0);
            }
         }

         if (MapSettingsManager.instance.field_637 && (MapSettingsManager.instance.field_638 > 0 || AbstractVoxelMap.instance.getMap().method_584() > 1.0F)) {
            for (int var5 = 0; var5 < this.getWidth(); var5++) {
               this.buffer.put(var5 * this.getWidth() * 4 + 7, (byte)0);
            }
         }

         if (MapSettingsManager.instance.field_637 && (MapSettingsManager.instance.field_638 > 0 || AbstractVoxelMap.instance.getMap().method_583() > 1.0F)) {
            for (int var6 = 0; var6 < this.getWidth(); var6++) {
               this.buffer.put(var6 * 4 + 3 + this.getWidth() * 4, (byte)0);
            }
         }
      }

      GL11.glBindTexture(3553, this.index);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10242, 33071);
      GL11.glTexParameteri(3553, 10243, 33071);
      GL11.glTexImage2D(3553, 0, 6408, this.getWidth(), this.getHeight(), 0, 32993, 5121, this.buffer);
   }

   public void blank() {
      for (int var1 = 0; var1 < this.bytes.length; var1++) {
         this.bytes[var1] = 0;
      }

      this.write();
   }

   @Override
   public void setRGB(int x, int y, int color24) {
      int var4 = (x + y * this.getWidth()) * 4;
      synchronized (this.bufferLock) {
         int var6 = color24 >> 24 & 0xFF;
         this.bytes[var4] = (byte)((color24 >> 0 & 0xFF) * var6 / 255);
         this.bytes[var4 + 1] = (byte)((color24 >> 8 & 0xFF) * var6 / 255);
         this.bytes[var4 + 2] = (byte)((color24 >> 16 & 0xFF) * var6 / 255);
         this.bytes[var4 + 3] = -1;
      }
   }

   public void moveX(int offset) {
      synchronized (this.bufferLock) {
         if (offset > 0) {
            System.arraycopy(this.bytes, offset * 4, this.bytes, 0, this.bytes.length - offset * 4);
         } else if (offset < 0) {
            System.arraycopy(this.bytes, 0, this.bytes, -offset * 4, this.bytes.length + offset * 4);
         }
      }
   }

   public void moveY(int offset) {
      synchronized (this.bufferLock) {
         if (offset > 0) {
            System.arraycopy(this.bytes, offset * this.getWidth() * 4, this.bytes, 0, this.bytes.length - offset * this.getWidth() * 4);
         } else if (offset < 0) {
            System.arraycopy(this.bytes, 0, this.bytes, -offset * this.getWidth() * 4, this.bytes.length + offset * this.getWidth() * 4);
         }
      }
   }
}
