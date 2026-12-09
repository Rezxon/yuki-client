package net.minecraft.world;

public class ColorizerGrass {
   private static int[] grassBuffer = new int[65536];

   public static void setGrassBiomeColorizer(int[] par1) {
      grassBuffer = par1;
   }

   public static int getGrassColor(double par1, double par2) {
      par2 *= par1;
      int var4 = (int)((1.0 - par1) * (double)255);
      int var5 = (int)((1.0 - par2) * (double)255);
      return grassBuffer[var5 << 8 | var4];
   }
}
