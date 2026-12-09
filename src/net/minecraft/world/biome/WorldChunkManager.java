package net.minecraft.world.biome;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class WorldChunkManager {
   private GenLayer genBiomes;
   private GenLayer biomeIndexLayer;
   private BiomeCache biomeCache = new BiomeCache(this);
   private List biomesToSpawnIn = new ArrayList();

   public WorldChunkManager() {
      this.biomesToSpawnIn.add(BiomeGenBase.forest);
      this.biomesToSpawnIn.add(BiomeGenBase.plains);
      this.biomesToSpawnIn.add(BiomeGenBase.taiga);
      this.biomesToSpawnIn.add(BiomeGenBase.taigaHills);
      this.biomesToSpawnIn.add(BiomeGenBase.forestHills);
      this.biomesToSpawnIn.add(BiomeGenBase.jungle);
      this.biomesToSpawnIn.add(BiomeGenBase.jungleHills);
   }

   public WorldChunkManager(long par1, WorldType par2) {
      this();
      GenLayer[] var4 = GenLayer.initializeAllBiomeGenerators(par1, par2);
      this.genBiomes = var4[0];
      this.biomeIndexLayer = var4[1];
   }

   public WorldChunkManager(World par1) {
      this(par1.getSeed(), par1.getWorldInfo().getTerrainType());
   }

   public List getBiomesToSpawnIn() {
      return this.biomesToSpawnIn;
   }

   public BiomeGenBase getBiomeGenAt(int par1, int par2) {
      return this.biomeCache.getBiomeGenAt(par1, par2);
   }

   public float[] getRainfall(float[] par1, int par2, int par3, int par4, int par5) {
      IntCache.resetIntCache();
      if (par1 == null || par1.length < par4 * par5) {
         par1 = new float[par4 * par5];
      }

      int[] var6 = this.biomeIndexLayer.getInts(par2, par3, par4, par5);

      for (int var7 = 0; var7 < par4 * par5; var7++) {
         try {
            float var8 = (float)BiomeGenBase.getBiome(var6[var7]).getIntRainfall() / (float)65536;
            if (var8 > 1.0F) {
               var8 = 1.0F;
            }

            par1[var7] = var8;
         } catch (Throwable var11) {
            CrashReport var9 = CrashReport.makeCrashReport(var11, "Invalid Biome id");
            CrashReportCategory var10 = var9.makeCategory("DownfallBlock");
            var10.addCrashSection("biome id", var7);
            var10.addCrashSection("downfalls[] size", par1.length);
            var10.addCrashSection("x", par2);
            var10.addCrashSection("z", par3);
            var10.addCrashSection("w", par4);
            var10.addCrashSection("h", par5);
            throw new ReportedException(var9);
         }
      }

      return par1;
   }

   public float getTemperatureAtHeight(float par1, int par2) {
      return par1;
   }

   public BiomeGenBase[] getBiomesForGeneration(BiomeGenBase[] par1, int par2, int par3, int par4, int par5) {
      IntCache.resetIntCache();
      if (par1 == null || par1.length < par4 * par5) {
         par1 = new BiomeGenBase[par4 * par5];
      }

      int[] var6 = this.genBiomes.getInts(par2, par3, par4, par5);

      try {
         for (int var7 = 0; var7 < par4 * par5; var7++) {
            par1[var7] = BiomeGenBase.getBiome(var6[var7]);
         }

         return par1;
      } catch (Throwable var10) {
         CrashReport var8 = CrashReport.makeCrashReport(var10, "Invalid Biome id");
         CrashReportCategory var9 = var8.makeCategory("RawBiomeBlock");
         var9.addCrashSection("biomes[] size", par1.length);
         var9.addCrashSection("x", par2);
         var9.addCrashSection("z", par3);
         var9.addCrashSection("w", par4);
         var9.addCrashSection("h", par5);
         throw new ReportedException(var8);
      }
   }

   public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] par1, int par2, int par3, int par4, int par5) {
      return this.getBiomeGenAt(par1, par2, par3, par4, par5, true);
   }

   public BiomeGenBase[] getBiomeGenAt(BiomeGenBase[] par1, int par2, int par3, int par4, int par5, boolean par6) {
      IntCache.resetIntCache();
      if (par1 == null || par1.length < par4 * par5) {
         par1 = new BiomeGenBase[par4 * par5];
      }

      if (par6 && par4 == 16 && par5 == 16 && (par2 & 15) == 0 && (par3 & 15) == 0) {
         BiomeGenBase[] var9 = this.biomeCache.getCachedBiomes(par2, par3);
         System.arraycopy(var9, 0, par1, 0, par4 * par5);
         return par1;
      } else {
         int[] var7 = this.biomeIndexLayer.getInts(par2, par3, par4, par5);

         for (int var8 = 0; var8 < par4 * par5; var8++) {
            par1[var8] = BiomeGenBase.getBiome(var7[var8]);
         }

         return par1;
      }
   }

   public boolean areBiomesViable(int par1, int par2, int par3, List par4) {
      IntCache.resetIntCache();
      int var5 = par1 - par3 >> 2;
      int var6 = par2 - par3 >> 2;
      int var7 = par1 + par3 >> 2;
      int var8 = par2 + par3 >> 2;
      int var9 = var7 - var5 + 1;
      int var10 = var8 - var6 + 1;
      int[] var11 = this.genBiomes.getInts(var5, var6, var9, var10);

      try {
         for (int var12 = 0; var12 < var9 * var10; var12++) {
            BiomeGenBase var16 = BiomeGenBase.getBiome(var11[var12]);
            if (!par4.contains(var16)) {
               return false;
            }
         }

         return true;
      } catch (Throwable var15) {
         CrashReport var13 = CrashReport.makeCrashReport(var15, "Invalid Biome id");
         CrashReportCategory var14 = var13.makeCategory("Layer");
         var14.addCrashSection("Layer", this.genBiomes.toString());
         var14.addCrashSection("x", par1);
         var14.addCrashSection("z", par2);
         var14.addCrashSection("radius", par3);
         var14.addCrashSection("allowed", par4);
         throw new ReportedException(var13);
      }
   }

   public ChunkPosition findBiomePosition(int var1, int var2, int var3, List var4, Random var5) {
      IntCache.resetIntCache();
      int var6 = var1 - var3 >> 2;
      int var7 = var2 - var3 >> 2;
      int var8 = var1 + var3 >> 2;
      int var9 = var2 + var3 >> 2;
      int var10 = var8 - var6 + 1;
      int var11 = var9 - var7 + 1;
      int[] var12 = this.genBiomes.getInts(var6, var7, var10, var11);
      ChunkPosition var13 = null;
      int var14 = 0;

      for (int var15 = 0; var15 < var10 * var11; var15++) {
         int var16 = var6 + var15 % var10 << 2;
         int var17 = var7 + var15 / var10 << 2;
         BiomeGenBase var18 = BiomeGenBase.getBiome(var12[var15]);
         if (var4.contains(var18) && (var13 == null || var5.nextInt(var14 + 1) == 0)) {
            var13 = new ChunkPosition(var16, 0, var17);
            var14++;
         }
      }

      return var13;
   }

   public void cleanupCache() {
      this.biomeCache.cleanupCache();
   }
}
