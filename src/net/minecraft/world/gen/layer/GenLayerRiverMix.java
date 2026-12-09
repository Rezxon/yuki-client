package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;

public class GenLayerRiverMix extends GenLayer {
   private GenLayer biomePatternGeneratorChain;
   private GenLayer riverPatternGeneratorChain;

   public GenLayerRiverMix(long par1, GenLayer par2, GenLayer par3) {
      super(par1);
      this.biomePatternGeneratorChain = par2;
      this.riverPatternGeneratorChain = par3;
   }

   @Override
   public void initWorldGenSeed(long par1) {
      this.biomePatternGeneratorChain.initWorldGenSeed(par1);
      this.riverPatternGeneratorChain.initWorldGenSeed(par1);
      super.initWorldGenSeed(par1);
   }

   @Override
   public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
      int[] var5 = this.biomePatternGeneratorChain.getInts(areaX, areaY, areaWidth, areaHeight);
      int[] var6 = this.riverPatternGeneratorChain.getInts(areaX, areaY, areaWidth, areaHeight);
      int[] var7 = IntCache.getIntCache(areaWidth * areaHeight);

      for (int var8 = 0; var8 < areaWidth * areaHeight; var8++) {
         if (var5[var8] == BiomeGenBase.ocean.biomeID || var5[var8] == BiomeGenBase.deepOcean.biomeID) {
            var7[var8] = var5[var8];
         } else if (var6[var8] == BiomeGenBase.river.biomeID) {
            if (var5[var8] == BiomeGenBase.icePlains.biomeID) {
               var7[var8] = BiomeGenBase.frozenRiver.biomeID;
            } else if (var5[var8] != BiomeGenBase.mushroomIsland.biomeID && var5[var8] != BiomeGenBase.mushroomIslandShore.biomeID) {
               var7[var8] = var6[var8] & 0xFF;
            } else {
               var7[var8] = BiomeGenBase.mushroomIslandShore.biomeID;
            }
         } else {
            var7[var8] = var5[var8];
         }
      }

      return var7;
   }
}
