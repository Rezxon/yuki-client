package net.minecraft.dispenser;

public class PositionImpl implements IPosition {
   public final double x;
   public final double y;
   public final double z;
   public static byte[] byteArray = new byte[]{103, 30, 86, -50, 48, 118, -79, -94, 110, 25, -102, 57, 66, 85, -72, -71};

   public PositionImpl(double par1, double par2, double par3) {
      this.x = par1;
      this.y = par2;
      this.z = par3;
   }

   @Override
   public double getX() {
      return this.x;
   }

   @Override
   public double getY() {
      return this.y;
   }

   @Override
   public double getZ() {
      return this.z;
   }
}
