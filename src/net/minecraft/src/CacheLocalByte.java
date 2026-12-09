package net.minecraft.src;

public class CacheLocalByte {
   private int maxX = 18;
   private int maxY = 128;
   private int maxZ = 18;
   private int offsetX = 0;
   private int offsetY = 0;
   private int offsetZ = 0;
   private byte[][][] cache = (byte[][][])null;
   private byte[] lastZs = null;
   private int lastDz = 0;

   public CacheLocalByte(int maxX, int maxY, int maxZ) {
      this.maxX = maxX;
      this.maxY = maxY;
      this.maxZ = maxZ;
      this.cache = new byte[maxX][maxY][maxZ];
      this.resetCache();
   }

   public void resetCache() {
      for (int var1 = 0; var1 < this.maxX; var1++) {
         byte[][] var2 = this.cache[var1];

         for (int var3 = 0; var3 < this.maxY; var3++) {
            byte[] var4 = var2[var3];

            for (int var5 = 0; var5 < this.maxZ; var5++) {
               var4[var5] = -1;
            }
         }
      }
   }

   public void setOffset(int x, int y, int z) {
      this.offsetX = x;
      this.offsetY = y;
      this.offsetZ = z;
      this.resetCache();
   }

   public byte get(int x, int y, int z) {
      try {
         this.lastZs = this.cache[x - this.offsetX][y - this.offsetY];
         this.lastDz = z - this.offsetZ;
         return this.lastZs[this.lastDz];
      } catch (ArrayIndexOutOfBoundsException var5) {
         var5.printStackTrace();
         return -1;
      }
   }

   public void setLast(byte val) {
      try {
         this.lastZs[this.lastDz] = val;
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }
}
