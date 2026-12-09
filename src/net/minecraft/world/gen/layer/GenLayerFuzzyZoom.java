package net.minecraft.world.gen.layer;

public class GenLayerFuzzyZoom extends GenLayerZoom {
   public GenLayerFuzzyZoom(long par1, GenLayer par2) {
      super(par1, par2);
   }

   @Override
   public int selectModeOrRandom(int var1, int var2, int var3, int var4) {
      return this.selectRandom(new int[]{var1, var2, var3, var4});
   }
}
