package net.minecraft.world;

public class ChunkCoordIntPair {
   public final int chunkXPos;
   public final int chunkZPos;
   private int chunkZPos_2 = 0;

   public ChunkCoordIntPair(int par1, int par2) {
      this.chunkXPos = par1;
      this.chunkZPos = par2;
   }

   public static long chunkXZ2Int(int par0, int par1) {
      return (long)par0 & 4294967295L | ((long)par1 & 4294967295L) << 32;
   }

   @Override
   public int hashCode() {
      if (this.chunkZPos_2 == 0) {
         int var1 = 1664525 * this.chunkXPos + 1013904223;
         int var2 = 1664525 * (this.chunkZPos ^ -559038737) + 1013904223;
         this.chunkZPos_2 = var1 ^ var2;
      }

      return this.chunkZPos_2;
   }

   @Override
   public boolean equals(Object par1Obj) {
      if (this == par1Obj) {
         return true;
      } else if (!(par1Obj instanceof ChunkCoordIntPair)) {
         return false;
      } else {
         ChunkCoordIntPair var2 = (ChunkCoordIntPair)par1Obj;
         return this.chunkXPos == var2.chunkXPos && this.chunkZPos == var2.chunkZPos;
      }
   }

   public int getCenterXPos() {
      return (this.chunkXPos << 4) + 8;
   }

   public int getCenterZPosition() {
      return (this.chunkZPos << 4) + 8;
   }

   public ChunkPosition func_151349_a(int par1) {
      return new ChunkPosition(this.getCenterXPos(), par1, this.getCenterZPosition());
   }

   @Override
   public String toString() {
      return "[" + this.chunkXPos + ", " + this.chunkZPos + "]";
   }
}
