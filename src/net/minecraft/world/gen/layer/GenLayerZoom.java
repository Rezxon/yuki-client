package net.minecraft.world.gen.layer;

public class GenLayerZoom extends GenLayer {
   public GenLayerZoom(long par1, GenLayer par2) {
      super(par1);
      super.parent = par2;
   }

   @Override
   public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
      int var5 = areaX >> 1;
      int var6 = areaY >> 1;
      int var7 = (areaWidth >> 1) + 2;
      int var8 = (areaHeight >> 1) + 2;
      int[] var9 = this.parent.getInts(var5, var6, var7, var8);
      int var10 = var7 - 1 << 1;
      int var11 = var8 - 1 << 1;
      int[] var12 = IntCache.getIntCache(var10 * var11);

      for (int var14 = 0; var14 < var8 - 1; var14++) {
         int var13 = (var14 << 1) * var10;
         int var15 = 0;
         int var16 = var9[var15 + 0 + (var14 + 0) * var7];

         for (int var17 = var9[var15 + 0 + (var14 + 1) * var7]; var15 < var7 - 1; var15++) {
            this.initChunkSeed((long)(var15 + var5 << 1), (long)(var14 + var6 << 1));
            int var18 = var9[var15 + 1 + (var14 + 0) * var7];
            int var19 = var9[var15 + 1 + (var14 + 1) * var7];
            var12[var13] = var16;
            var12[var13++ + var10] = this.selectRandom(new int[]{var16, var17});
            var12[var13] = this.selectRandom(new int[]{var16, var18});
            var12[var13++ + var10] = this.selectModeOrRandom(var16, var18, var17, var19);
            var16 = var18;
            var17 = var19;
         }
      }

      int[] var22 = IntCache.getIntCache(areaWidth * areaHeight);

      for (int var21 = 0; var21 < areaHeight; var21++) {
         System.arraycopy(var12, (var21 + (areaY & 1)) * var10 + (areaX & 1), var22, var21 * areaWidth, areaWidth);
      }

      return var22;
   }

   public static GenLayer magnify(long par1, GenLayer par2, int par3) {
      Object var4 = par2;

      for (int var5 = 0; var5 < par3; var5++) {
         var4 = new GenLayerZoom(par1 + (long)var5, (GenLayer)var4);
      }

      return (GenLayer)var4;
   }
}
