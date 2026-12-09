package net.minecraft.pathfinding;

import net.minecraft.util.MathHelper;

public class PathPoint {
   public final int xCoord;
   public final int yCoord;
   public final int zCoord;
   private final int hash;
   public int index = -1;
   public float totalPathDistance;
   public float distanceToNext;
   public float distanceToTarget;
   public PathPoint previous;
   public boolean visited;

   public PathPoint(int par1, int par2, int par3) {
      this.xCoord = par1;
      this.yCoord = par2;
      this.zCoord = par3;
      this.hash = makeHash(par1, par2, par3);
   }

   public static int makeHash(int par1, int par2, int par3) {
      return par2 & 0xFF | (par1 & 32767) << 8 | (par3 & 32767) << 24 | (par1 < 0 ? Integer.MIN_VALUE : 0) | (par3 < 0 ? 32768 : 0);
   }

   public float distanceTo(PathPoint par1) {
      float var2 = (float)(par1.xCoord - this.xCoord);
      float var3 = (float)(par1.yCoord - this.yCoord);
      float var4 = (float)(par1.zCoord - this.zCoord);
      return MathHelper.sqrt_float(var2 * var2 + var3 * var3 + var4 * var4);
   }

   public float distanceToSquared(PathPoint par1) {
      float var2 = (float)(par1.xCoord - this.xCoord);
      float var3 = (float)(par1.yCoord - this.yCoord);
      float var4 = (float)(par1.zCoord - this.zCoord);
      return var2 * var2 + var3 * var3 + var4 * var4;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (!(p_equals_1_ instanceof PathPoint)) {
         return false;
      } else {
         PathPoint var2 = (PathPoint)p_equals_1_;
         return this.hash == var2.hash && this.xCoord == var2.xCoord && this.yCoord == var2.yCoord && this.zCoord == var2.zCoord;
      }
   }

   @Override
   public int hashCode() {
      return this.hash;
   }

   public boolean isAssigned() {
      return this.index >= 0;
   }

   @Override
   public String toString() {
      return this.xCoord + ", " + this.yCoord + ", " + this.zCoord;
   }
}
