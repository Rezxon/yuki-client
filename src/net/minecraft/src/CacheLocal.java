package net.minecraft.src;

public class CacheLocal {
   private int maxX = 18;
   private int maxY = 128;
   private int maxZ = 18;
   private int offsetX = 0;
   private int offsetY = 0;
   private int offsetZ = 0;
   private int[][][] cache = (int[][][])null;
   private int[] lastZs = null;
   private int lastDz = 0;

   public CacheLocal(int maxX, int maxY, int maxZ) {
      this.maxX = maxX;
      this.maxY = maxY;
      this.maxZ = maxZ;
      this.cache = new int[maxX][maxY][maxZ];
      this.resetCache();
   }

   public void resetCache() {
      for (int var1 = 0; var1 < this.maxX; var1++) {
         int[][] var2 = this.cache[var1];

         for (int var3 = 0; var3 < this.maxY; var3++) {
            int[] var4 = var2[var3];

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

   public int get(int x, int y, int z) {
      try {
         this.lastZs = this.cache[x - this.offsetX][y - this.offsetY];
         this.lastDz = z - this.offsetZ;
         return this.lastZs[this.lastDz];
      } catch (ArrayIndexOutOfBoundsException var5) {
         var5.printStackTrace();
         return -1;
      }
   }

   public void setLast(int val) {
      try {
         this.lastZs[this.lastDz] = val;
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }
}
