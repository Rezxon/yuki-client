package net.minecraft.util;

public class AxisAlignedBB {
   public double minX;
   public double minY;
   public double minZ;
   public double maxX;
   public double maxY;
   public double maxZ;

   public static AxisAlignedBB getBoundingBox(double x1, double y1, double z1, double x2, double y2, double z2) {
      return new AxisAlignedBB(x1, y1, z1, x2, y2, z2);
   }

   public AxisAlignedBB(double par1, double par2, double par3, double par4, double par5, double par6) {
      this.minX = par1;
      this.minY = par2;
      this.minZ = par3;
      this.maxX = par4;
      this.maxY = par5;
      this.maxZ = par6;
   }

   public AxisAlignedBB setBounds(double x1, double y1, double z1, double x2, double y2, double z2) {
      this.minX = x1;
      this.minY = y1;
      this.minZ = z1;
      this.maxX = x2;
      this.maxY = y2;
      this.maxZ = z2;
      return this;
   }

   public AxisAlignedBB addCoord(double x, double y, double z) {
      double var7 = this.minX;
      double var9 = this.minY;
      double var11 = this.minZ;
      double var13 = this.maxX;
      double var15 = this.maxY;
      double var17 = this.maxZ;
      if (x < 0.0) {
         var7 += x;
      }

      if (x > 0.0) {
         var13 += x;
      }

      if (y < 0.0) {
         var9 += y;
      }

      if (y > 0.0) {
         var15 += y;
      }

      if (z < 0.0) {
         var11 += z;
      }

      if (z > 0.0) {
         var17 += z;
      }

      return getBoundingBox(var7, var9, var11, var13, var15, var17);
   }

   public AxisAlignedBB expand(double x, double y, double z) {
      double var7 = this.minX - x;
      double var9 = this.minY - y;
      double var11 = this.minZ - z;
      double var13 = this.maxX + x;
      double var15 = this.maxY + y;
      double var17 = this.maxZ + z;
      return getBoundingBox(var7, var9, var11, var13, var15, var17);
   }

   public AxisAlignedBB union(AxisAlignedBB other) {
      double var2 = Math.min(this.minX, other.minX);
      double var4 = Math.min(this.minY, other.minY);
      double var6 = Math.min(this.minZ, other.minZ);
      double var8 = Math.max(this.maxX, other.maxX);
      double var10 = Math.max(this.maxY, other.maxY);
      double var12 = Math.max(this.maxZ, other.maxZ);
      return getBoundingBox(var2, var4, var6, var8, var10, var12);
   }

   public AxisAlignedBB getOffsetBoundingBox(double x, double y, double z) {
      return getBoundingBox(this.minX + x, this.minY + y, this.minZ + z, this.maxX + x, this.maxY + y, this.maxZ + z);
   }

   public double calculateXOffset(AxisAlignedBB other, double par2) {
      if (!(other.maxY > this.minY) || !(other.minY < this.maxY)) {
         return par2;
      } else if (other.maxZ > this.minZ && other.minZ < this.maxZ) {
         if (par2 > 0.0 && other.maxX <= this.minX) {
            double var4 = this.minX - other.maxX;
            if (var4 < par2) {
               par2 = var4;
            }
         }

         if (par2 < 0.0 && other.minX >= this.maxX) {
            double var6 = this.maxX - other.minX;
            if (var6 > par2) {
               par2 = var6;
            }
         }

         return par2;
      } else {
         return par2;
      }
   }

   public double calculateYOffset(AxisAlignedBB other, double par2) {
      if (!(other.maxX > this.minX) || !(other.minX < this.maxX)) {
         return par2;
      } else if (other.maxZ > this.minZ && other.minZ < this.maxZ) {
         if (par2 > 0.0 && other.maxY <= this.minY) {
            double var4 = this.minY - other.maxY;
            if (var4 < par2) {
               par2 = var4;
            }
         }

         if (par2 < 0.0 && other.minY >= this.maxY) {
            double var6 = this.maxY - other.minY;
            if (var6 > par2) {
               par2 = var6;
            }
         }

         return par2;
      } else {
         return par2;
      }
   }

   public double calculateZOffset(AxisAlignedBB other, double par2) {
      if (!(other.maxX > this.minX) || !(other.minX < this.maxX)) {
         return par2;
      } else if (other.maxY > this.minY && other.minY < this.maxY) {
         if (par2 > 0.0 && other.maxZ <= this.minZ) {
            double var4 = this.minZ - other.maxZ;
            if (var4 < par2) {
               par2 = var4;
            }
         }

         if (par2 < 0.0 && other.minZ >= this.maxZ) {
            double var6 = this.maxZ - other.minZ;
            if (var6 > par2) {
               par2 = var6;
            }
         }

         return par2;
      } else {
         return par2;
      }
   }

   public boolean intersectsWith(AxisAlignedBB other) {
      return !(other.maxX > this.minX) || !(other.minX < this.maxX)
         ? false
         : (other.maxY > this.minY && other.minY < this.maxY ? other.maxZ > this.minZ && other.minZ < this.maxZ : false);
   }

   public AxisAlignedBB offset(double x, double y, double z) {
      this.minX += x;
      this.minY += y;
      this.minZ += z;
      this.maxX += x;
      this.maxY += y;
      this.maxZ += z;
      return this;
   }

   public boolean isVecInside(Vec3 vec) {
      return !(vec.xCoord > this.minX) || !(vec.xCoord < this.maxX)
         ? false
         : (vec.yCoord > this.minY && vec.yCoord < this.maxY ? vec.zCoord > this.minZ && vec.zCoord < this.maxZ : false);
   }

   public double getAverageEdgeLength() {
      double var1 = this.maxX - this.minX;
      double var3 = this.maxY - this.minY;
      double var5 = this.maxZ - this.minZ;
      return (var1 + var3 + var5) / (double)3;
   }

   public AxisAlignedBB contract(double x, double y, double z) {
      double var7 = this.minX + x;
      double var9 = this.minY + y;
      double var11 = this.minZ + z;
      double var13 = this.maxX - x;
      double var15 = this.maxY - y;
      double var17 = this.maxZ - z;
      return getBoundingBox(var7, var9, var11, var13, var15, var17);
   }

   public AxisAlignedBB copy() {
      return getBoundingBox(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
   }

   public MovingObjectPosition calculateIntercept(Vec3 par1, Vec3 par2) {
      Vec3 var3 = par1.getIntermediateWithXValue(par2, this.minX);
      Vec3 var4 = par1.getIntermediateWithXValue(par2, this.maxX);
      Vec3 var5 = par1.getIntermediateWithYValue(par2, this.minY);
      Vec3 var6 = par1.getIntermediateWithYValue(par2, this.maxY);
      Vec3 var7 = par1.getIntermediateWithZValue(par2, this.minZ);
      Vec3 var8 = par1.getIntermediateWithZValue(par2, this.maxZ);
      if (!this.isVecInYZ(var3)) {
         var3 = null;
      }

      if (!this.isVecInYZ(var4)) {
         var4 = null;
      }

      if (!this.isVecInXZ(var5)) {
         var5 = null;
      }

      if (!this.isVecInXZ(var6)) {
         var6 = null;
      }

      if (!this.isVecInXY(var7)) {
         var7 = null;
      }

      if (!this.isVecInXY(var8)) {
         var8 = null;
      }

      Vec3 var9 = null;
      if (var3 != null && (var9 == null || par1.squareDistanceTo(var3) < par1.squareDistanceTo(var9))) {
         var9 = var3;
      }

      if (var4 != null && (var9 == null || par1.squareDistanceTo(var4) < par1.squareDistanceTo(var9))) {
         var9 = var4;
      }

      if (var5 != null && (var9 == null || par1.squareDistanceTo(var5) < par1.squareDistanceTo(var9))) {
         var9 = var5;
      }

      if (var6 != null && (var9 == null || par1.squareDistanceTo(var6) < par1.squareDistanceTo(var9))) {
         var9 = var6;
      }

      if (var7 != null && (var9 == null || par1.squareDistanceTo(var7) < par1.squareDistanceTo(var9))) {
         var9 = var7;
      }

      if (var8 != null && (var9 == null || par1.squareDistanceTo(var8) < par1.squareDistanceTo(var9))) {
         var9 = var8;
      }

      if (var9 == null) {
         return null;
      } else {
         byte var10 = -1;
         if (var9 == var3) {
            var10 = 4;
         }

         if (var9 == var4) {
            var10 = 5;
         }

         if (var9 == var5) {
            var10 = 0;
         }

         if (var9 == var6) {
            var10 = 1;
         }

         if (var9 == var7) {
            var10 = 2;
         }

         if (var9 == var8) {
            var10 = 3;
         }

         return new MovingObjectPosition(0, 0, 0, var10, var9);
      }
   }

   private boolean isVecInYZ(Vec3 vec) {
      return vec == null ? false : vec.yCoord >= this.minY && vec.yCoord <= this.maxY && vec.zCoord >= this.minZ && vec.zCoord <= this.maxZ;
   }

   private boolean isVecInXZ(Vec3 vec) {
      return vec == null ? false : vec.xCoord >= this.minX && vec.xCoord <= this.maxX && vec.zCoord >= this.minZ && vec.zCoord <= this.maxZ;
   }

   private boolean isVecInXY(Vec3 vec) {
      return vec == null ? false : vec.xCoord >= this.minX && vec.xCoord <= this.maxX && vec.yCoord >= this.minY && vec.yCoord <= this.maxY;
   }

   public void setBB(AxisAlignedBB other) {
      this.minX = other.minX;
      this.minY = other.minY;
      this.minZ = other.minZ;
      this.maxX = other.maxX;
      this.maxY = other.maxY;
      this.maxZ = other.maxZ;
   }

   @Override
   public String toString() {
      return "box[" + this.minX + ", " + this.minY + ", " + this.minZ + " -> " + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
   }
}
