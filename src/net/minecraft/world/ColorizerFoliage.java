package net.minecraft.world;

public class ColorizerFoliage {
   private static int[] foliageBuffer = new int[65536];

   public static void setFoliageBiomeColorizer(int[] par1) {
      foliageBuffer = par1;
   }

   public static int getFoliageColor(double par1, double par2) {
      par2 *= par1;
      int var4 = (int)((1.0 - par1) * (double)255);
      int var5 = (int)((1.0 - par2) * (double)255);
      return foliageBuffer[var5 << 8 | var4];
   }

   public static int getFoliageColorPine() {
      return 6396257;
   }

   public static int getFoliageColorBirch() {
      return 8431445;
   }

   public static int getFoliageColorBasic() {
      return 4764952;
   }
}
