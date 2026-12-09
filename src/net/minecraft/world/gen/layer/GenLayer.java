package net.minecraft.world.gen.layer;

import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;

public abstract class GenLayer {
   private long worldGenSeed;
   public GenLayer parent;
   private long chunkSeed;
   public long baseSeed;

   public static GenLayer[] initializeAllBiomeGenerators(long par1, WorldType par2) {
      boolean var3 = false;
      GenLayerIsland var4 = new GenLayerIsland(1L);
      GenLayerFuzzyZoom var5 = new GenLayerFuzzyZoom(2000L, var4);
      GenLayerAddIsland var6 = new GenLayerAddIsland(1L, var5);
      GenLayerZoom var7 = new GenLayerZoom(2001L, var6);
      var6 = new GenLayerAddIsland(2L, var7);
      var6 = new GenLayerAddIsland(50L, var6);
      var6 = new GenLayerAddIsland(70L, var6);
      GenLayerRemoveTooMuchOcean var8 = new GenLayerRemoveTooMuchOcean(2L, var6);
      GenLayerAddSnow var9 = new GenLayerAddSnow(2L, var8);
      var6 = new GenLayerAddIsland(3L, var9);
      GenLayerEdge var10 = new GenLayerEdge(2L, var6, GenLayerEdge.Mode.COOL_WARM);
      var10 = new GenLayerEdge(2L, var10, GenLayerEdge.Mode.HEAT_ICE);
      var10 = new GenLayerEdge(3L, var10, GenLayerEdge.Mode.SPECIAL);
      var7 = new GenLayerZoom(2002L, var10);
      var7 = new GenLayerZoom(2003L, var7);
      var6 = new GenLayerAddIsland(4L, var7);
      GenLayerAddMushroomIsland var11 = new GenLayerAddMushroomIsland(5L, var6);
      GenLayerDeepOcean var12 = new GenLayerDeepOcean(4L, var11);
      GenLayer var13 = GenLayerZoom.magnify(1000L, var12, 0);
      byte var14 = 4;
      if (par2 == WorldType.LARGE_BIOMES) {
         var14 = 6;
      }

      if (var3) {
         var14 = 4;
      }

      GenLayer var15 = GenLayerZoom.magnify(1000L, var13, 0);
      GenLayerRiverInit var16 = new GenLayerRiverInit(100L, var15);
      Object var17 = new GenLayerBiome(200L, var13, par2);
      if (!var3) {
         GenLayer var18 = GenLayerZoom.magnify(1000L, (GenLayer)var17, 2);
         var17 = new GenLayerBiomeEdge(1000L, var18);
      }

      GenLayer var37 = GenLayerZoom.magnify(1000L, var16, 2);
      GenLayerHills var19 = new GenLayerHills(1000L, (GenLayer)var17, var37);
      var15 = GenLayerZoom.magnify(1000L, var16, 2);
      var15 = GenLayerZoom.magnify(1000L, var15, var14);
      GenLayerRiver var20 = new GenLayerRiver(1L, var15);
      GenLayerSmooth var21 = new GenLayerSmooth(1000L, var20);
      var17 = new GenLayerRareBiome(1001L, var19);

      for (int var22 = 0; var22 < var14; var22++) {
         var17 = new GenLayerZoom((long)(1000 + var22), (GenLayer)var17);
         if (var22 == 0) {
            var17 = new GenLayerAddIsland(3L, (GenLayer)var17);
         }

         if (var22 == 1) {
            var17 = new GenLayerShore(1000L, (GenLayer)var17);
         }
      }

      GenLayerSmooth var38 = new GenLayerSmooth(1000L, (GenLayer)var17);
      GenLayerRiverMix var23 = new GenLayerRiverMix(100L, var38, var21);
      GenLayerVoronoiZoom var24 = new GenLayerVoronoiZoom(10L, var23);
      var23.initWorldGenSeed(par1);
      var24.initWorldGenSeed(par1);
      return new GenLayer[]{var23, var24, var23};
   }

   public GenLayer(long par1) {
      this.baseSeed = par1;
      this.baseSeed = this.baseSeed * (this.baseSeed * 6364136223846793005L + 1442695040888963407L);
      this.baseSeed += par1;
      this.baseSeed = this.baseSeed * (this.baseSeed * 6364136223846793005L + 1442695040888963407L);
      this.baseSeed += par1;
      this.baseSeed = this.baseSeed * (this.baseSeed * 6364136223846793005L + 1442695040888963407L);
      this.baseSeed += par1;
   }

   public void initWorldGenSeed(long par1) {
      this.worldGenSeed = par1;
      if (this.parent != null) {
         this.parent.initWorldGenSeed(par1);
      }

      this.worldGenSeed = this.worldGenSeed * (this.worldGenSeed * 6364136223846793005L + 1442695040888963407L);
      this.worldGenSeed = this.worldGenSeed + this.baseSeed;
      this.worldGenSeed = this.worldGenSeed * (this.worldGenSeed * 6364136223846793005L + 1442695040888963407L);
      this.worldGenSeed = this.worldGenSeed + this.baseSeed;
      this.worldGenSeed = this.worldGenSeed * (this.worldGenSeed * 6364136223846793005L + 1442695040888963407L);
      this.worldGenSeed = this.worldGenSeed + this.baseSeed;
   }

   public void initChunkSeed(long par1, long par2) {
      this.chunkSeed = this.worldGenSeed;
      this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
      this.chunkSeed += par1;
      this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
      this.chunkSeed += par2;
      this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
      this.chunkSeed += par1;
      this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
      this.chunkSeed += par2;
   }

   public int nextInt(int par1) {
      int var2 = (int)((this.chunkSeed >> 24) % (long)par1);
      if (var2 < 0) {
         var2 += par1;
      }

      this.chunkSeed = this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
      this.chunkSeed = this.chunkSeed + this.worldGenSeed;
      return var2;
   }

   public abstract int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight);

   public static boolean biomesEqualOrMesaPlateau(final int biomeIDA, final int biomeIDB) {
      if (biomeIDA == biomeIDB) {
         return true;
      } else if (biomeIDA != BiomeGenBase.mesaPlateau_F.biomeID && biomeIDA != BiomeGenBase.mesaPlateau.biomeID) {
         try {
            return BiomeGenBase.getBiome(biomeIDA) != null && BiomeGenBase.getBiome(biomeIDB) != null
               ? BiomeGenBase.getBiome(biomeIDA).isEqualTo(BiomeGenBase.getBiome(biomeIDB))
               : false;
         } catch (Throwable var5) {
            CrashReport var3 = CrashReport.makeCrashReport(var5, "Comparing biomes");
            CrashReportCategory var4 = var3.makeCategory("Biomes being compared");
            var4.addCrashSection("Biome A ID", biomeIDA);
            var4.addCrashSection("Biome B ID", biomeIDB);
            var4.addCrashSectionCallable("Biome A", new Callable() {
               public String call() {
                  return String.valueOf(BiomeGenBase.getBiome(biomeIDA));
               }
            });
            var4.addCrashSectionCallable("Biome B", new Callable() {
               public String call() {
                  return String.valueOf(BiomeGenBase.getBiome(biomeIDB));
               }
            });
            throw new ReportedException(var3);
         }
      } else {
         return biomeIDB == BiomeGenBase.mesaPlateau_F.biomeID || biomeIDB == BiomeGenBase.mesaPlateau.biomeID;
      }
   }

   public static boolean isBiomeOceanic(int var0) {
      return var0 == BiomeGenBase.ocean.biomeID || var0 == BiomeGenBase.deepOcean.biomeID || var0 == BiomeGenBase.frozenOcean.biomeID;
   }

   public int selectRandom(int... var1) {
      return var1[this.nextInt(var1.length)];
   }

   public int selectModeOrRandom(int var1, int var2, int var3, int var4) {
      return var2 == var3 && var3 == var4
         ? var2
         : (
            var1 == var2 && var1 == var3
               ? var1
               : (
                  var1 == var2 && var1 == var4
                     ? var1
                     : (
                        var1 == var3 && var1 == var4
                           ? var1
                           : (
                              var1 == var2 && var3 != var4
                                 ? var1
                                 : (
                                    var1 == var3 && var2 != var4
                                       ? var1
                                       : (
                                          var1 == var4 && var2 != var3
                                             ? var1
                                             : (
                                                var2 == var3 && var1 != var4
                                                   ? var2
                                                   : (
                                                      var2 == var4 && var1 != var3
                                                         ? var2
                                                         : (var3 == var4 && var1 != var2 ? var3 : this.selectRandom(var1, var2, var3, var4))
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }
}
