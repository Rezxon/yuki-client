package com.thevoxelbox.voxelmap.util;

import com.thevoxelbox.voxelmap.interfaces.IMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.chunk.Chunk;

public class MapChunkCache {
   private int width;
   private int height;
   private Chunk lastPlayerChunk = null;
   private MapChunk[] mapChunks;
   private boolean loaded = false;
   private IMap minimap;

   public MapChunkCache(int width, int height, IMap minimap) {
      this.width = width;
      this.height = height;
      this.mapChunks = new MapChunk[width * height];
      this.minimap = minimap;
   }

   public void centerChunks(int playerX, int playerZ) {
      Chunk var3 = Minecraft.getMinecraft().theWorld.getChunkFromBlockCoords(playerX, playerZ);
      if (var3 != this.lastPlayerChunk) {
         if (this.lastPlayerChunk == null) {
            this.fillAllChunks(playerX, playerZ);
            this.lastPlayerChunk = var3;
            return;
         }

         int var4 = this.width / 2;
         int var5 = this.height / 2;
         int var6 = var3.xPosition - this.lastPlayerChunk.xPosition;
         int var7 = var3.zPosition - this.lastPlayerChunk.zPosition;
         if (Math.abs(var6) < this.width && Math.abs(var7) < this.height && var3.worldObj.equals(this.lastPlayerChunk.worldObj)) {
            this.moveX(var6);
            this.moveZ(var7);

            for (int var8 = var7 > 0 ? this.height - var7 : 0; var8 < (var7 > 0 ? this.height : -var7); var8++) {
               for (int var9 = 0; var9 < this.width; var9++) {
                  this.mapChunks[var9 + var8 * this.width] = new MapChunk(var3.xPosition - (var4 - var9), var3.zPosition - (var5 - var8));
               }
            }

            for (int var10 = 0; var10 < this.height; var10++) {
               for (int var11 = var6 > 0 ? this.width - var6 : 0; var11 < (var6 > 0 ? this.width : -var6); var11++) {
                  this.mapChunks[var11 + var10 * this.width] = new MapChunk(var3.xPosition - (var4 - var11), var3.zPosition - (var5 - var10));
               }
            }
         } else {
            this.fillAllChunks(playerX, playerZ);
         }

         this.lastPlayerChunk = var3;
      }
   }

   public void fillAllChunks(int playerX, int playerZ) {
      Chunk var3 = Minecraft.getMinecraft().theWorld.getChunkFromBlockCoords(playerX, playerZ);
      int var4 = this.width / 2;
      int var5 = this.height / 2;

      for (int var6 = 0; var6 < this.height; var6++) {
         for (int var7 = 0; var7 < this.width; var7++) {
            this.mapChunks[var7 + var6 * this.width] = new MapChunk(var3.xPosition - (var4 - var7), var3.zPosition - (var5 - var6));
         }
      }

      this.loaded = true;
   }

   public void moveX(int offset) {
      if (offset > 0) {
         System.arraycopy(this.mapChunks, offset, this.mapChunks, 0, this.mapChunks.length - offset);
      } else if (offset < 0) {
         System.arraycopy(this.mapChunks, 0, this.mapChunks, -offset, this.mapChunks.length + offset);
      }
   }

   public void moveZ(int offset) {
      if (offset > 0) {
         System.arraycopy(this.mapChunks, offset * this.width, this.mapChunks, 0, this.mapChunks.length - offset * this.width);
      } else if (offset < 0) {
         System.arraycopy(this.mapChunks, 0, this.mapChunks, -offset * this.width, this.mapChunks.length + offset * this.width);
      }
   }

   public void calculateChunks(boolean realTimeUpdate) {
      if (this.loaded) {
         for (int var2 = this.height - 1; var2 >= 0; var2--) {
            for (int var3 = 0; var3 < this.width; var3++) {
               this.mapChunks[var3 + var2 * this.width].calculateChunk(this.minimap, realTimeUpdate);
            }
         }
      }
   }
}
