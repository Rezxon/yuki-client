package net.minecraft.pathfinding;

import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

public class PathEntity {
   private final PathPoint[] points;
   private int currentPathIndex;
   private int pathLength;

   public PathEntity(PathPoint[] par1) {
      this.points = par1;
      this.pathLength = par1.length;
   }

   public void incrementPathIndex() {
      this.currentPathIndex++;
   }

   public boolean isFinished() {
      return this.currentPathIndex >= this.pathLength;
   }

   public PathPoint getFinalPathPoint() {
      return this.pathLength > 0 ? this.points[this.pathLength - 1] : null;
   }

   public PathPoint getPathPointFromIndex(int par1) {
      return this.points[par1];
   }

   public int getCurrentPathLength() {
      return this.pathLength;
   }

   public void setCurrentPathLength(int par1) {
      this.pathLength = par1;
   }

   public int getCurrentPathIndex() {
      return this.currentPathIndex;
   }

   public void setCurrentPathIndex(int par1) {
      this.currentPathIndex = par1;
   }

   public Vec3 getVectorFromIndex(Entity par1, int par2) {
      double var3 = (double)this.points[par2].xCoord + (double)((int)(par1.width + 1.0F)) * 0.7105263F * 0.7037037316663777;
      double var5 = (double)this.points[par2].yCoord;
      double var7 = (double)this.points[par2].zCoord + (double)((int)(par1.width + 1.0F)) * 2.3333333101537495 * 0.21428572F;
      return Vec3.createVectorHelper(var3, var5, var7);
   }

   public Vec3 getPosition(Entity par1) {
      return this.getVectorFromIndex(par1, this.currentPathIndex);
   }

   public boolean isSamePath(PathEntity par1) {
      if (par1 == null) {
         return false;
      } else if (par1.points.length != this.points.length) {
         return false;
      } else {
         for (int var2 = 0; var2 < this.points.length; var2++) {
            if (this.points[var2].xCoord != par1.points[var2].xCoord
               || this.points[var2].yCoord != par1.points[var2].yCoord
               || this.points[var2].zCoord != par1.points[var2].zCoord) {
               return false;
            }
         }

         return true;
      }
   }

   public boolean isDestinationSame(Vec3 par1) {
      PathPoint var2 = this.getFinalPathPoint();
      return var2 == null ? false : var2.xCoord == (int)par1.xCoord && var2.zCoord == (int)par1.zCoord;
   }
}
