package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenJungle;
import net.minecraft.world.biome.BiomeGenMesa;

public class GenLayerShore extends GenLayer {
   public GenLayerShore(long par1, GenLayer par2) {
      super(par1);
      this.parent = par2;
   }

   @Override
   public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
      int[] var5 = this.parent.getInts(areaX - 1, areaY - 1, areaWidth + 2, areaHeight + 2);
      int[] var6 = IntCache.getIntCache(areaWidth * areaHeight);

      for (int var7 = 0; var7 < areaHeight; var7++) {
         for (int var8 = 0; var8 < areaWidth; var8++) {
            this.initChunkSeed((long)(var8 + areaX), (long)(var7 + areaY));
            int var9 = var5[var8 + 1 + (var7 + 1) * (areaWidth + 2)];
            BiomeGenBase var10 = BiomeGenBase.getBiome(var9);
            if (var9 == BiomeGenBase.mushroomIsland.biomeID) {
               int var11 = var5[var8 + 1 + (var7 + 1 - 1) * (areaWidth + 2)];
               int var12 = var5[var8 + 1 + 1 + (var7 + 1) * (areaWidth + 2)];
               int var13 = var5[var8 + 1 - 1 + (var7 + 1) * (areaWidth + 2)];
               int var14 = var5[var8 + 1 + (var7 + 1 + 1) * (areaWidth + 2)];
               if (var11 != BiomeGenBase.ocean.biomeID
                  && var12 != BiomeGenBase.ocean.biomeID
                  && var13 != BiomeGenBase.ocean.biomeID
                  && var14 != BiomeGenBase.ocean.biomeID) {
                  var6[var8 + var7 * areaWidth] = var9;
               } else {
                  var6[var8 + var7 * areaWidth] = BiomeGenBase.mushroomIslandShore.biomeID;
               }
            } else if (var10 != null && var10.getBiomeClass() == BiomeGenJungle.class) {
               int var17 = var5[var8 + 1 + (var7 + 1 - 1) * (areaWidth + 2)];
               int var20 = var5[var8 + 1 + 1 + (var7 + 1) * (areaWidth + 2)];
               int var23 = var5[var8 + 1 - 1 + (var7 + 1) * (areaWidth + 2)];
               int var26 = var5[var8 + 1 + (var7 + 1 + 1) * (areaWidth + 2)];
               if (!this.func_151631_c(var17) || !this.func_151631_c(var20) || !this.func_151631_c(var23) || !this.func_151631_c(var26)) {
                  var6[var8 + var7 * areaWidth] = BiomeGenBase.jungleEdge.biomeID;
               } else if (!isBiomeOceanic(var17) && !isBiomeOceanic(var20) && !isBiomeOceanic(var23) && !isBiomeOceanic(var26)) {
                  var6[var8 + var7 * areaWidth] = var9;
               } else {
                  var6[var8 + var7 * areaWidth] = BiomeGenBase.beach.biomeID;
               }
            } else if (var9 == BiomeGenBase.extremeHills.biomeID
               || var9 == BiomeGenBase.extremeHillsPlus.biomeID
               || var9 == BiomeGenBase.extremeHillsEdge.biomeID) {
               this.func_151632_a(var5, var6, var8, var7, areaWidth, var9, BiomeGenBase.stoneBeach.biomeID);
            } else if (var10 != null && var10.func_150559_j()) {
               this.func_151632_a(var5, var6, var8, var7, areaWidth, var9, BiomeGenBase.coldBeach.biomeID);
            } else if (var9 == BiomeGenBase.mesa.biomeID || var9 == BiomeGenBase.mesaPlateau_F.biomeID) {
               int var16 = var5[var8 + 1 + (var7 + 1 - 1) * (areaWidth + 2)];
               int var19 = var5[var8 + 1 + 1 + (var7 + 1) * (areaWidth + 2)];
               int var22 = var5[var8 + 1 - 1 + (var7 + 1) * (areaWidth + 2)];
               int var25 = var5[var8 + 1 + (var7 + 1 + 1) * (areaWidth + 2)];
               if (isBiomeOceanic(var16) || isBiomeOceanic(var19) || isBiomeOceanic(var22) || isBiomeOceanic(var25)) {
                  var6[var8 + var7 * areaWidth] = var9;
               } else if (this.func_151633_d(var16) && this.func_151633_d(var19) && this.func_151633_d(var22) && this.func_151633_d(var25)) {
                  var6[var8 + var7 * areaWidth] = var9;
               } else {
                  var6[var8 + var7 * areaWidth] = BiomeGenBase.desert.biomeID;
               }
            } else if (var9 != BiomeGenBase.ocean.biomeID
               && var9 != BiomeGenBase.deepOcean.biomeID
               && var9 != BiomeGenBase.river.biomeID
               && var9 != BiomeGenBase.swampland.biomeID) {
               int var15 = var5[var8 + 1 + (var7 + 1 - 1) * (areaWidth + 2)];
               int var18 = var5[var8 + 1 + 1 + (var7 + 1) * (areaWidth + 2)];
               int var21 = var5[var8 + 1 - 1 + (var7 + 1) * (areaWidth + 2)];
               int var24 = var5[var8 + 1 + (var7 + 1 + 1) * (areaWidth + 2)];
               if (!isBiomeOceanic(var15) && !isBiomeOceanic(var18) && !isBiomeOceanic(var21) && !isBiomeOceanic(var24)) {
                  var6[var8 + var7 * areaWidth] = var9;
               } else {
                  var6[var8 + var7 * areaWidth] = BiomeGenBase.beach.biomeID;
               }
            } else {
               var6[var8 + var7 * areaWidth] = var9;
            }
         }
      }

      return var6;
   }

   private void func_151632_a(int[] par1, int[] par2, int par3, int par4, int par5, int par6, int par7) {
      if (isBiomeOceanic(par6)) {
         par2[par3 + par4 * par5] = par6;
      } else {
         int var8 = par1[par3 + 1 + (par4 + 1 - 1) * (par5 + 2)];
         int var9 = par1[par3 + 1 + 1 + (par4 + 1) * (par5 + 2)];
         int var10 = par1[par3 + 1 - 1 + (par4 + 1) * (par5 + 2)];
         int var11 = par1[par3 + 1 + (par4 + 1 + 1) * (par5 + 2)];
         if (!isBiomeOceanic(var8) && !isBiomeOceanic(var9) && !isBiomeOceanic(var10) && !isBiomeOceanic(var11)) {
            par2[par3 + par4 * par5] = par6;
         } else {
            par2[par3 + par4 * par5] = par7;
         }
      }
   }

   private boolean func_151631_c(int par1) {
      return BiomeGenBase.getBiome(par1) != null && BiomeGenBase.getBiome(par1).getBiomeClass() == BiomeGenJungle.class
         ? true
         : par1 == BiomeGenBase.jungleEdge.biomeID
            || par1 == BiomeGenBase.jungle.biomeID
            || par1 == BiomeGenBase.jungleHills.biomeID
            || par1 == BiomeGenBase.forest.biomeID
            || par1 == BiomeGenBase.taiga.biomeID
            || isBiomeOceanic(par1);
   }

   private boolean func_151633_d(int par1) {
      return BiomeGenBase.getBiome(par1) != null && BiomeGenBase.getBiome(par1) instanceof BiomeGenMesa;
   }
}
