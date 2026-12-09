package net.minecraft.util;

public class ChunkCoordinates implements Comparable {
   public int posX;
   public int posY;
   public int posZ;

   public ChunkCoordinates() {
   }

   public ChunkCoordinates(int par1, int par2, int par3) {
      this.posX = par1;
      this.posY = par2;
      this.posZ = par3;
   }

   public ChunkCoordinates(ChunkCoordinates par1) {
      this.posX = par1.posX;
      this.posY = par1.posY;
      this.posZ = par1.posZ;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (!(p_equals_1_ instanceof ChunkCoordinates)) {
         return false;
      } else {
         ChunkCoordinates var2 = (ChunkCoordinates)p_equals_1_;
         return this.posX == var2.posX && this.posY == var2.posY && this.posZ == var2.posZ;
      }
   }

   @Override
   public int hashCode() {
      return this.posX + this.posZ << 8 + this.posY << 16;
   }

   public int compareTo(ChunkCoordinates p_compareTo_1_) {
      return this.posY == p_compareTo_1_.posY
         ? (this.posZ == p_compareTo_1_.posZ ? this.posX - p_compareTo_1_.posX : this.posZ - p_compareTo_1_.posZ)
         : this.posY - p_compareTo_1_.posY;
   }

   public void set(int x, int y, int z) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
   }

   public float getDistanceSquared(int x, int y, int z) {
      float var4 = (float)(this.posX - x);
      float var5 = (float)(this.posY - y);
      float var6 = (float)(this.posZ - z);
      return var4 * var4 + var5 * var5 + var6 * var6;
   }

   public float getDistanceSquaredToChunkCoordinates(ChunkCoordinates other) {
      return this.getDistanceSquared(other.posX, other.posY, other.posZ);
   }

   @Override
   public String toString() {
      return "Pos{x=" + this.posX + ", y=" + this.posY + ", z=" + this.posZ + '}';
   }

   @Override
   public int compareTo(Object p_compareTo_1_) {
      return this.compareTo((ChunkCoordinates)p_compareTo_1_);
   }
}
