package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenVillage;

public class ChunkProviderGenerate implements IChunkProvider {
   private Random rand;
   private NoiseGeneratorOctaves field_147431_j;
   private NoiseGeneratorOctaves field_147432_k;
   private NoiseGeneratorOctaves field_147429_l;
   private NoiseGeneratorPerlin field_147430_m;
   public NoiseGeneratorOctaves noiseGen5;
   public NoiseGeneratorOctaves noiseGen6;
   public NoiseGeneratorOctaves mobSpawnerNoise;
   private World worldObj;
   private final boolean mapFeaturesEnabled;
   private WorldType field_147435_p;
   private final double[] field_147434_q;
   private final float[] parabolicField;
   private double[] stoneNoise = new double[256];
   private MapGenBase caveGenerator = new MapGenCaves();
   private MapGenStronghold strongholdGenerator = new MapGenStronghold();
   private MapGenVillage villageGenerator = new MapGenVillage();
   private MapGenMineshaft mineshaftGenerator = new MapGenMineshaft();
   private MapGenScatteredFeature scatteredFeatureGenerator = new MapGenScatteredFeature();
   private MapGenBase ravineGenerator = new MapGenRavine();
   private BiomeGenBase[] biomesForGeneration;
   public double[] field_147427_d;
   public double[] field_147428_e;
   public double[] field_147425_f;
   public double[] field_147426_g;
   public int[][] field_73219_j = new int[32][32];

   public ChunkProviderGenerate(World par1, long par2, boolean par3) {
      this.worldObj = par1;
      this.mapFeaturesEnabled = par3;
      this.field_147435_p = par1.getWorldInfo().getTerrainType();
      this.rand = new Random(par2);
      this.field_147431_j = new NoiseGeneratorOctaves(this.rand, 16);
      this.field_147432_k = new NoiseGeneratorOctaves(this.rand, 16);
      this.field_147429_l = new NoiseGeneratorOctaves(this.rand, 8);
      this.field_147430_m = new NoiseGeneratorPerlin(this.rand, 4);
      this.noiseGen5 = new NoiseGeneratorOctaves(this.rand, 10);
      this.noiseGen6 = new NoiseGeneratorOctaves(this.rand, 16);
      this.mobSpawnerNoise = new NoiseGeneratorOctaves(this.rand, 8);
      this.field_147434_q = new double[825];
      this.parabolicField = new float[25];

      for (int var5 = -2; var5 <= 2; var5++) {
         for (int var6 = -2; var6 <= 2; var6++) {
            float var7 = 10.0F / MathHelper.sqrt_float((float)(var5 * var5 + var6 * var6) + 0.2F);
            this.parabolicField[var5 + 2 + (var6 + 2) * 5] = var7;
         }
      }
   }

   public void func_147424_a(int par1, int par2, Block[] par3) {
      byte var4 = 63;
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().getBiomesForGeneration(this.biomesForGeneration, par1 * 4 - 2, par2 * 4 - 2, 10, 10);
      this.func_147423_a(par1 * 4, 0, par2 * 4);

      for (int var5 = 0; var5 < 4; var5++) {
         int var6 = var5 * 5;
         int var7 = (var5 + 1) * 5;

         for (int var8 = 0; var8 < 4; var8++) {
            int var9 = (var6 + var8) * 33;
            int var10 = (var6 + var8 + 1) * 33;
            int var11 = (var7 + var8) * 33;
            int var12 = (var7 + var8 + 1) * 33;

            for (int var13 = 0; var13 < 32; var13++) {
               double var14 = 0.125;
               double var16 = this.field_147434_q[var9 + var13];
               double var18 = this.field_147434_q[var10 + var13];
               double var20 = this.field_147434_q[var11 + var13];
               double var22 = this.field_147434_q[var12 + var13];
               double var24 = (this.field_147434_q[var9 + var13 + 1] - var16) * var14;
               double var26 = (this.field_147434_q[var10 + var13 + 1] - var18) * var14;
               double var28 = (this.field_147434_q[var11 + var13 + 1] - var20) * var14;
               double var30 = (this.field_147434_q[var12 + var13 + 1] - var22) * var14;

               for (int var32 = 0; var32 < 8; var32++) {
                  double var33 = 0.25;
                  double var35 = var16;
                  double var37 = var18;
                  double var39 = (var20 - var16) * var33;
                  double var41 = (var22 - var18) * var33;

                  for (int var43 = 0; var43 < 4; var43++) {
                     int var44 = var43 + var5 * 4 << 12 | 0 + var8 * 4 << 8 | var13 * 8 + var32;
                     short var45 = 256;
                     var44 -= var45;
                     double var46 = 0.25;
                     double var48 = (var37 - var35) * var46;
                     double var50 = var35 - var48;

                     for (int var52 = 0; var52 < 4; var52++) {
                        if ((var50 += var48) > 0.0) {
                           par3[var44 += var45] = Blocks.stone;
                        } else if (var13 * 8 + var32 < var4) {
                           par3[var44 += var45] = Blocks.water;
                        } else {
                           par3[var44 += var45] = null;
                        }
                     }

                     var35 += var39;
                     var37 += var41;
                  }

                  var16 += var24;
                  var18 += var26;
                  var20 += var28;
                  var22 += var30;
               }
            }
         }
      }
   }

   public void replaceBlocksForBiome(int var1, int var2, Block[] var3, byte[] var4, BiomeGenBase[] var5) {
      double var6 = 0.03125;
      this.stoneNoise = this.field_147430_m.func_151599_a(this.stoneNoise, (double)(var1 * 16), (double)(var2 * 16), 16, 16, var6 * 2.0, var6 * 2.0, 1.0);

      for (int var8 = 0; var8 < 16; var8++) {
         for (int var9 = 0; var9 < 16; var9++) {
            BiomeGenBase var10 = var5[var9 + var8 * 16];
            var10.genTerrainBlocks(this.worldObj, this.rand, var3, var4, var1 * 16 + var8, var2 * 16 + var9, this.stoneNoise[var9 + var8 * 16]);
         }
      }
   }

   @Override
   public Chunk loadChunk(int par1, int par2) {
      return this.provideChunk(par1, par2);
   }

   @Override
   public Chunk provideChunk(int par1, int par2) {
      this.rand.setSeed((long)par1 * 341873128712L + (long)par2 * 132897987541L);
      Block[] var3 = new Block[65536];
      byte[] var4 = new byte[65536];
      this.func_147424_a(par1, par2, var3);
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, par1 * 16, par2 * 16, 16, 16);
      this.replaceBlocksForBiome(par1, par2, var3, var4, this.biomesForGeneration);
      this.caveGenerator.generate(this, this.worldObj, par1, par2, var3);
      this.ravineGenerator.generate(this, this.worldObj, par1, par2, var3);
      if (this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generate(this, this.worldObj, par1, par2, var3);
         this.villageGenerator.generate(this, this.worldObj, par1, par2, var3);
         this.strongholdGenerator.generate(this, this.worldObj, par1, par2, var3);
         this.scatteredFeatureGenerator.generate(this, this.worldObj, par1, par2, var3);
      }

      Chunk var5 = new Chunk(this.worldObj, var3, var4, par1, par2);
      byte[] var6 = var5.getBiomeArray();

      for (int var7 = 0; var7 < var6.length; var7++) {
         var6[var7] = (byte)this.biomesForGeneration[var7].biomeID;
      }

      var5.generateSkylightMap();
      return var5;
   }

   private void func_147423_a(int par1, int par2, int par3) {
      double var4 = 684.412;
      double var6 = 684.412;
      double var8 = 512.0;
      double var10 = 512.0;
      this.field_147426_g = this.noiseGen6.generateNoiseOctaves(this.field_147426_g, par1, par3, 5, 5, 200.0, 200.0, 0.5);
      this.field_147427_d = this.field_147429_l
         .generateNoiseOctaves(this.field_147427_d, par1, par2, par3, 5, 33, 5, 8.555150000000001, 4.277575000000001, 8.555150000000001);
      this.field_147428_e = this.field_147431_j.generateNoiseOctaves(this.field_147428_e, par1, par2, par3, 5, 33, 5, 684.412, 684.412, 684.412);
      this.field_147425_f = this.field_147432_k.generateNoiseOctaves(this.field_147425_f, par1, par2, par3, 5, 33, 5, 684.412, 684.412, 684.412);
      boolean var12 = false;
      boolean var13 = false;
      int var14 = 0;
      int var15 = 0;
      double var16 = 8.5;

      for (int var18 = 0; var18 < 5; var18++) {
         for (int var19 = 0; var19 < 5; var19++) {
            float var20 = 0.0F;
            float var21 = 0.0F;
            float var22 = 0.0F;
            byte var23 = 2;
            BiomeGenBase var24 = this.biomesForGeneration[var18 + 2 + (var19 + 2) * 10];

            for (int var25 = -var23; var25 <= var23; var25++) {
               for (int var26 = -var23; var26 <= var23; var26++) {
                  BiomeGenBase var27 = this.biomesForGeneration[var18 + var25 + 2 + (var19 + var26 + 2) * 10];
                  float var28 = var27.minHeight;
                  float var29 = var27.maxHeight;
                  if (this.field_147435_p == WorldType.AMPLIFIED && var28 > 0.0F) {
                     var28 = 1.0F + var28 * 2.0F;
                     var29 = 1.0F + var29 * 4.0F;
                  }

                  float var30 = this.parabolicField[var25 + 2 + (var26 + 2) * 5] / (var28 + 2.0F);
                  if (var27.minHeight > var24.minHeight) {
                     var30 /= 2.0F;
                  }

                  var20 += var29 * var30;
                  var21 += var28 * var30;
                  var22 += var30;
               }
            }

            var20 /= var22;
            var21 /= var22;
            var20 = var20 * 1.2295774F * 0.73195875F + 0.1F;
            var21 = (var21 * 4.0F - 1.0F) / 8.0F;
            double var50 = this.field_147426_g[var15] / 8000.0;
            if (var50 < 0.0) {
               var50 = -var50 * 3.6666667F * 0.08181818004482053;
            }

            var50 = var50 * 3.0 - 2.0;
            if (var50 < 0.0) {
               var50 /= 2.0;
               if (var50 < -1.0) {
                  var50 = -1.0;
               }

               var50 /= 1.4;
               var50 /= 2.0;
            } else {
               if (var50 > 1.0) {
                  var50 = 1.0;
               }

               var50 /= 8.0;
            }

            var15++;
            double var55 = (double)var21;
            double var58 = (double)var20;
            var55 += var50 * 0.12112676402070992 * 1.6511627F;
            var55 = var55 * 1.0416666F * 8.160000311279308 / 8.0;
            double var31 = 8.5 + var55 * 4.0;

            for (int var33 = 0; var33 < 33; var33++) {
               double var34 = ((double)var33 - var31) * 12.0 * 128.0 / 256.0 / var58;
               if (var34 < 0.0) {
                  var34 *= 4.0;
               }

               double var36 = this.field_147428_e[var14] / 512.0;
               double var38 = this.field_147425_f[var14] / 512.0;
               double var40 = (this.field_147427_d[var14] / 10.0 + 1.0) / 2.0;
               double var42 = MathHelper.denormalizeClamp(var36, var38, var40) - var34;
               if (var33 > 29) {
                  double var44 = (double)((float)(var33 - 29) / 3.0F);
                  var42 = var42 * (1.0 - var44) + -10.0 * var44;
               }

               this.field_147434_q[var14] = var42;
               var14++;
            }
         }
      }
   }

   @Override
   public boolean chunkExists(int par1, int par2) {
      return true;
   }

   @Override
   public void populate(IChunkProvider par1, int par2, int par3) {
      BlockFalling.fallInstantly = true;
      int var4 = par2 * 16;
      int var5 = par3 * 16;
      BiomeGenBase var6 = this.worldObj.a_(var4 + 16, var5 + 16);
      this.rand.setSeed(this.worldObj.getSeed());
      long var7 = this.rand.nextLong() / 2L * 2L + 1L;
      long var9 = this.rand.nextLong() / 2L * 2L + 1L;
      this.rand.setSeed((long)par2 * var7 + (long)par3 * var9 ^ this.worldObj.getSeed());
      boolean var11 = false;
      if (this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generateStructuresInChunk(this.worldObj, this.rand, par2, par3);
         var11 = this.villageGenerator.generateStructuresInChunk(this.worldObj, this.rand, par2, par3);
         this.strongholdGenerator.generateStructuresInChunk(this.worldObj, this.rand, par2, par3);
         this.scatteredFeatureGenerator.generateStructuresInChunk(this.worldObj, this.rand, par2, par3);
      }

      if (var6 != BiomeGenBase.desert && var6 != BiomeGenBase.desertHills && !var11 && this.rand.nextInt(4) == 0) {
         int var12 = var4 + this.rand.nextInt(16) + 8;
         int var13 = this.rand.nextInt(256);
         int var14 = var5 + this.rand.nextInt(16) + 8;
         new WorldGenLakes(Blocks.water).a_(this.worldObj, this.rand, var12, var13, var14);
      }

      if (!var11 && this.rand.nextInt(8) == 0) {
         int var18 = var4 + this.rand.nextInt(16) + 8;
         int var21 = this.rand.nextInt(this.rand.nextInt(248) + 8);
         int var24 = var5 + this.rand.nextInt(16) + 8;
         if (var21 < 63 || this.rand.nextInt(10) == 0) {
            new WorldGenLakes(Blocks.lava).a_(this.worldObj, this.rand, var18, var21, var24);
         }
      }

      for (int var19 = 0; var19 < 8; var19++) {
         int var22 = var4 + this.rand.nextInt(16) + 8;
         int var25 = this.rand.nextInt(256);
         int var15 = var5 + this.rand.nextInt(16) + 8;
         new WorldGenDungeons().a_(this.worldObj, this.rand, var22, var25, var15);
      }

      var6.decorate(this.worldObj, this.rand, var4, var5);
      SpawnerAnimals.performWorldGenSpawning(this.worldObj, var6, var4 + 8, var5 + 8, 16, 16, this.rand);
      var4 += 8;
      var5 += 8;

      for (int var20 = 0; var20 < 16; var20++) {
         for (int var23 = 0; var23 < 16; var23++) {
            int var26 = this.worldObj.getPrecipitationHeight(var4 + var20, var5 + var23);
            if (this.worldObj.isBlockFreezable(var20 + var4, var26 - 1, var23 + var5)) {
               this.worldObj.setBlock(var20 + var4, var26 - 1, var23 + var5, Blocks.ice, 0, 2);
            }

            if (this.worldObj.canSnowAt(var20 + var4, var26, var23 + var5, true)) {
               this.worldObj.setBlock(var20 + var4, var26, var23 + var5, Blocks.snow_layer, 0, 2);
            }
         }
      }

      BlockFalling.fallInstantly = false;
   }

   @Override
   public boolean saveChunks(boolean par1, IProgressUpdate par2) {
      return true;
   }

   @Override
   public void saveExtraData() {
   }

   @Override
   public boolean unloadQueuedChunks() {
      return false;
   }

   @Override
   public boolean canSave() {
      return true;
   }

   @Override
   public String makeString() {
      return "RandomLevelSource";
   }

   @Override
   public List getPossibleCreatures(EnumCreatureType par1, int par2, int par3, int par4) {
      BiomeGenBase var5 = this.worldObj.a_(par2, par4);
      return par1 == EnumCreatureType.monster && this.scatteredFeatureGenerator.func_143030_a(par2, par3, par4)
         ? this.scatteredFeatureGenerator.B_()
         : var5.getSpawnableList(par1);
   }

   @Override
   public ChunkPosition findClosestStructure(World var1, String var2, int var3, int var4, int var5) {
      return "Stronghold".equals(var2) && this.strongholdGenerator != null ? this.strongholdGenerator.getNearestInstance(var1, var3, var4, var5) : null;
   }

   @Override
   public int getLoadedChunkCount() {
      return 0;
   }

   @Override
   public void recreateStructures(int par1, int par2) {
      if (this.mapFeaturesEnabled) {
         this.mineshaftGenerator.generate(this, this.worldObj, par1, par2, (Block[])null);
         this.villageGenerator.generate(this, this.worldObj, par1, par2, (Block[])null);
         this.strongholdGenerator.generate(this, this.worldObj, par1, par2, (Block[])null);
         this.scatteredFeatureGenerator.generate(this, this.worldObj, par1, par2, (Block[])null);
      }
   }
}
