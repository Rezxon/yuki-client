package net.minecraft.util;

public class Vec3 {
   public double xCoord;
   public double yCoord;
   public double zCoord;

   public static Vec3 createVectorHelper(double x, double y, double z) {
      return new Vec3(x, y, z);
   }

   public Vec3(double par1, double par2, double par3) {
      if (par1 == (double)0) {
         par1 = 0.0;
      }

      if (par2 == (double)0) {
         par2 = 0.0;
      }

      if (par3 == (double)0) {
         par3 = 0.0;
      }

      this.xCoord = par1;
      this.yCoord = par2;
      this.zCoord = par3;
   }

   public Vec3 setComponents(double x, double y, double z) {
      this.xCoord = x;
      this.yCoord = y;
      this.zCoord = z;
      return this;
   }

   public Vec3 subtract(Vec3 vec) {
      return createVectorHelper(vec.xCoord - this.xCoord, vec.yCoord - this.yCoord, vec.zCoord - this.zCoord);
   }

   public Vec3 normalize() {
      double var1 = (double)MathHelper.sqrt_double(this.xCoord * this.xCoord + this.yCoord * this.yCoord + this.zCoord * this.zCoord);
      return var1 < 0.9726027F * 1.0281690296212071E-4
         ? createVectorHelper(0.0, 0.0, 0.0)
         : createVectorHelper(this.xCoord / var1, this.yCoord / var1, this.zCoord / var1);
   }

   public double dotProduct(Vec3 vec) {
      return this.xCoord * vec.xCoord + this.yCoord * vec.yCoord + this.zCoord * vec.zCoord;
   }

   public Vec3 crossProduct(Vec3 vec) {
      return createVectorHelper(
         this.yCoord * vec.zCoord - this.zCoord * vec.yCoord,
         this.zCoord * vec.xCoord - this.xCoord * vec.zCoord,
         this.xCoord * vec.yCoord - this.yCoord * vec.xCoord
      );
   }

   public Vec3 addVector(double x, double y, double z) {
      return createVectorHelper(this.xCoord + x, this.yCoord + y, this.zCoord + z);
   }

   public double distanceTo(Vec3 vec) {
      double var2 = vec.xCoord - this.xCoord;
      double var4 = vec.yCoord - this.yCoord;
      double var6 = vec.zCoord - this.zCoord;
      return (double)MathHelper.sqrt_double(var2 * var2 + var4 * var4 + var6 * var6);
   }

   public double squareDistanceTo(Vec3 vec) {
      double var2 = vec.xCoord - this.xCoord;
      double var4 = vec.yCoord - this.yCoord;
      double var6 = vec.zCoord - this.zCoord;
      return var2 * var2 + var4 * var4 + var6 * var6;
   }

   public double squareDistanceTo(double x, double y, double z) {
      double var7 = x - this.xCoord;
      double var9 = y - this.yCoord;
      double var11 = z - this.zCoord;
      return var7 * var7 + var9 * var9 + var11 * var11;
   }

   public double lengthVector() {
      return (double)MathHelper.sqrt_double(this.xCoord * this.xCoord + this.yCoord * this.yCoord + this.zCoord * this.zCoord);
   }

   public Vec3 getIntermediateWithXValue(Vec3 vec, double x) {
      double var4 = vec.xCoord - this.xCoord;
      double var6 = vec.yCoord - this.yCoord;
      double var8 = vec.zCoord - this.zCoord;
      if (var4 * var4 < 1.583333414752338E-7 * 0.6315789F) {
         return null;
      } else {
         double var10 = (x - this.xCoord) / var4;
         return var10 >= 0.0 && var10 <= 1.0 ? createVectorHelper(this.xCoord + var4 * var10, this.yCoord + var6 * var10, this.zCoord + var8 * var10) : null;
      }
   }

   public Vec3 getIntermediateWithYValue(Vec3 vec, double y) {
      double var4 = vec.xCoord - this.xCoord;
      double var6 = vec.yCoord - this.yCoord;
      double var8 = vec.zCoord - this.zCoord;
      if (var6 * var6 < 0.82828283F * 1.2073170802589025E-7) {
         return null;
      } else {
         double var10 = (y - this.yCoord) / var6;
         return var10 >= 0.0 && var10 <= 1.0 ? createVectorHelper(this.xCoord + var4 * var10, this.yCoord + var6 * var10, this.zCoord + var8 * var10) : null;
      }
   }

   public Vec3 getIntermediateWithZValue(Vec3 vec, double z) {
      double var4 = vec.xCoord - this.xCoord;
      double var6 = vec.yCoord - this.yCoord;
      double var8 = vec.zCoord - this.zCoord;
      if (var8 * var8 < 0.64705884F * 1.5454545132696412E-7) {
         return null;
      } else {
         double var10 = (z - this.zCoord) / var8;
         return var10 >= 0.0 && var10 <= 1.0 ? createVectorHelper(this.xCoord + var4 * var10, this.yCoord + var6 * var10, this.zCoord + var8 * var10) : null;
      }
   }

   @Override
   public String toString() {
      return "(" + this.xCoord + ", " + this.yCoord + ", " + this.zCoord + ")";
   }

   public void rotateAroundX(float angle) {
      float var2 = MathHelper.cos(angle);
      float var3 = MathHelper.sin(angle);
      double var4 = this.xCoord;
      double var6 = this.yCoord * (double)var2 + this.zCoord * (double)var3;
      double var8 = this.zCoord * (double)var2 - this.yCoord * (double)var3;
      this.setComponents(var4, var6, var8);
   }

   public void rotateAroundY(float angle) {
      float var2 = MathHelper.cos(angle);
      float var3 = MathHelper.sin(angle);
      double var4 = this.xCoord * (double)var2 + this.zCoord * (double)var3;
      double var6 = this.yCoord;
      double var8 = this.zCoord * (double)var2 - this.xCoord * (double)var3;
      this.setComponents(var4, var6, var8);
   }

   public void rotateAroundZ(float angle) {
      float var2 = MathHelper.cos(angle);
      float var3 = MathHelper.sin(angle);
      double var4 = this.xCoord * (double)var2 + this.yCoord * (double)var3;
      double var6 = this.yCoord * (double)var2 - this.xCoord * (double)var3;
      double var8 = this.zCoord;
      this.setComponents(var4, var6, var8);
   }
}
