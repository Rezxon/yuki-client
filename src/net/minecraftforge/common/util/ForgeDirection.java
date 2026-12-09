package net.minecraftforge.common.util;

public enum ForgeDirection {
   DOWN(0, -1, 0),
   UP(0, 1, 0),
   NORTH(0, 0, -1),
   SOUTH(0, 0, 1),
   WEST(-1, 0, 0),
   EAST(1, 0, 0),
   UNKNOWN(0, 0, 0);

   public final int offsetX;
   public final int offsetY;
   public final int offsetZ;
   public final int flag;
   public static final ForgeDirection[] VALID_DIRECTIONS = new ForgeDirection[]{DOWN, UP, NORTH, SOUTH, WEST, EAST};
   public static final int[] OPPOSITES = new int[]{1, 0, 3, 2, 5, 4, 6};

   private ForgeDirection(int par3, int par4, int par5) {
      this.offsetX = par3;
      this.offsetY = par4;
      this.offsetZ = par5;
      this.flag = 1 << this.ordinal();
   }

   public static ForgeDirection getOrientation(int var0) {
      return var0 >= 0 && var0 < VALID_DIRECTIONS.length ? VALID_DIRECTIONS[var0] : UNKNOWN;
   }

   public ForgeDirection getOpposite() {
      return getOrientation(OPPOSITES[this.ordinal()]);
   }
}
