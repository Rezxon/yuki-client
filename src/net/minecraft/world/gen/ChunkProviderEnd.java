package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

public class ChunkProviderEnd implements IChunkProvider {
   private Random endRNG;
   private NoiseGeneratorOctaves noiseGen1;
   private NoiseGeneratorOctaves noiseGen2;
   private NoiseGeneratorOctaves noiseGen3;
   public NoiseGeneratorOctaves noiseGen4;
   public NoiseGeneratorOctaves noiseGen5;
   private World endWorld;
   private double[] densities;
   private BiomeGenBase[] biomesForGeneration;
   public double[] noiseData1;
   public double[] noiseData2;
   public double[] noiseData3;
   public double[] noiseData4;
   public double[] noiseData5;
   public int[][] field_73203_h = new int[32][32];

   public ChunkProviderEnd(World par1, long par2) {
      this.endWorld = par1;
      this.endRNG = new Random(par2);
      this.noiseGen1 = new NoiseGeneratorOctaves(this.endRNG, 16);
      this.noiseGen2 = new NoiseGeneratorOctaves(this.endRNG, 16);
      this.noiseGen3 = new NoiseGeneratorOctaves(this.endRNG, 8);
      this.noiseGen4 = new NoiseGeneratorOctaves(this.endRNG, 10);
      this.noiseGen5 = new NoiseGeneratorOctaves(this.endRNG, 16);
   }

   public void func_147420_a(int par1, int par2, Block[] par3, BiomeGenBase[] par4) {
      byte var5 = 2;
      int var6 = var5 + 1;
      byte var7 = 33;
      int var8 = var5 + 1;
      this.densities = this.initializeNoiseField(this.densities, par1 * var5, 0, par2 * var5, var6, var7, var8);

      for (int var9 = 0; var9 < var5; var9++) {
         for (int var10 = 0; var10 < var5; var10++) {
            for (int var11 = 0; var11 < 32; var11++) {
               double var12 = 1.0853659F * 0.23033707063015413;
               double var14 = this.densities[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 0];
               double var16 = this.densities[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 0];
               double var18 = this.densities[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 0];
               double var20 = this.densities[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 0];
               double var22 = (this.densities[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 1] - var14) * var12;
               double var24 = (this.densities[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 1] - var16) * var12;
               double var26 = (this.densities[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 1] - var18) * var12;
               double var28 = (this.densities[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 1] - var20) * var12;

               for (int var30 = 0; var30 < 4; var30++) {
                  double var31 = 0.022569443846558363 * 5.5384617F;
                  double var33 = var14;
                  double var35 = var16;
                  double var37 = (var18 - var14) * var31;
                  double var39 = (var20 - var16) * var31;

                  for (int var41 = 0; var41 < 8; var41++) {
                     int var42 = var41 + var9 * 8 << 11 | 0 + var10 * 8 << 7 | var11 * 4 + var30;
                     short var43 = 128;
                     double var44 = 8.333333F * 0.015000000572204611;
                     double var46 = var33;
                     double var48 = (var35 - var33) * var44;

                     for (int var50 = 0; var50 < 8; var50++) {
                        Block var51 = null;
                        if (var46 > 0.0) {
                           var51 = Blocks.end_stone;
                        }

                        par3[var42] = var51;
                        var42 += var43;
                        var46 += var48;
                     }

                     var33 += var37;
                     var35 += var39;
                  }

                  var14 += var22;
                  var16 += var24;
                  var18 += var26;
                  var20 += var28;
               }
            }
         }
      }
   }

   public void func_147421_b(int par1, int par2, Block[] par3, BiomeGenBase[] par4) {
      for (int var5 = 0; var5 < 16; var5++) {
         for (int var6 = 0; var6 < 16; var6++) {
            byte var7 = 1;
            int var8 = -1;
            Block var9 = Blocks.end_stone;
            Block var10 = Blocks.end_stone;

            for (int var11 = 127; var11 >= 0; var11--) {
               int var12 = (var6 * 16 + var5) * 128 + var11;
               Block var13 = par3[var12];
               if (var13 == null || var13.getMaterial() == Material.air) {
                  var8 = -1;
               } else if (var13 == Blocks.stone) {
                  if (var8 == -1) {
                     if (var7 <= 0) {
                        var9 = null;
                        var10 = Blocks.end_stone;
                     }

                     var8 = var7;
                     if (var11 >= 0) {
                        par3[var12] = var9;
                     } else {
                        par3[var12] = var10;
                     }
                  } else if (var8 > 0) {
                     var8--;
                     par3[var12] = var10;
                  }
               }
            }
         }
      }
   }

   @Override
   public Chunk loadChunk(int par1, int par2) {
      return this.provideChunk(par1, par2);
   }

   @Override
   public Chunk provideChunk(int par1, int par2) {
      this.endRNG.setSeed((long)par1 * 341873128712L + (long)par2 * 132897987541L);
      Block[] var3 = new Block[32768];
      this.biomesForGeneration = this.endWorld.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, par1 * 16, par2 * 16, 16, 16);
      this.func_147420_a(par1, par2, var3, this.biomesForGeneration);
      this.func_147421_b(par1, par2, var3, this.biomesForGeneration);
      Chunk var4 = new Chunk(this.endWorld, var3, par1, par2);
      byte[] var5 = var4.getBiomeArray();

      for (int var6 = 0; var6 < var5.length; var6++) {
         var5[var6] = (byte)this.biomesForGeneration[var6].biomeID;
      }

      var4.generateSkylightMap();
      return var4;
   }

   private double[] initializeNoiseField(double[] par1, int par2, int par3, int par4, int par5, int par6, int par7) {
      if (par1 == null) {
         par1 = new double[par5 * par6 * par7];
      }

      double var8 = 1.3880597F * 493.07099874414814;
      double var10 = 216.58607006654069 * 3.16F;
      this.noiseData4 = this.noiseGen4
         .generateNoiseOctaves(
            this.noiseData4, par2, par4, par5, par7, 1.9122940640086548 * 0.5862069F, 1.6F * 0.7006249895598741, 0.2674418560165274 * 1.8695652F
         );
      this.noiseData5 = this.noiseGen5
         .generateNoiseOctaves(this.noiseData5, par2, par4, par5, par7, (double)200, (double)200, 0.6142857362542842 * 0.81395346F);
      var8 *= (double)2;
      this.noiseData1 = this.noiseGen3
         .generateNoiseOctaves(this.noiseData1, par2, par3, par4, par5, par6, par7, var8 / (double)80, var10 / (double)160, var8 / (double)80);
      this.noiseData2 = this.noiseGen1.generateNoiseOctaves(this.noiseData2, par2, par3, par4, par5, par6, par7, var8, var10, var8);
      this.noiseData3 = this.noiseGen2.generateNoiseOctaves(this.noiseData3, par2, par3, par4, par5, par6, par7, var8, var10, var8);
      int var12 = 0;
      int var13 = 0;

      for (int var14 = 0; var14 < par5; var14++) {
         for (int var15 = 0; var15 < par7; var15++) {
            double var16 = (this.noiseData4[var13] + (double)256) / (double)512;
            if (var16 > 1.0) {
               var16 = 1.0;
            }

            double var18 = this.noiseData5[var13] / (double)8000;
            if (var18 < 0.0) {
               var18 = -var18 * 1.2173913F * 0.24642858192020578;
            }

            var18 = var18 * (double)3 - (double)2;
            float var20 = (float)(var14 + par2 - 0) / 1.0F;
            float var21 = (float)(var15 + par4 - 0) / 1.0F;
            float var22 = (float)100 - MathHelper.sqrt_float(var20 * var20 + var21 * var21) * (float)8;
            if (var22 > (float)80) {
               var22 = (float)80;
            }

            if (var22 < (float)-100) {
               var22 = (float)-100;
            }

            if (var18 > 1.0) {
               var18 = 1.0;
            }

            var18 /= (double)8;
            var18 = 0.0;
            if (var16 < 0.0) {
               var16 = 0.0;
            }

            var16 += 0.13114754098360656 * 3.8125;
            var18 = var18 * (double)par6 / (double)16;
            var13++;
            double var23 = (double)par6 / (double)2;

            for (int var25 = 0; var25 < par6; var25++) {
               double var26 = 0.0;
               double var28 = ((double)var25 - var23) * (double)8 / var16;
               if (var28 < 0.0) {
                  var28 *= (double)-1;
               }

               double var30 = this.noiseData2[var12] / (double)512;
               double var32 = this.noiseData3[var12] / (double)512;
               double var34 = (this.noiseData1[var12] / (double)10 + 1.0) / (double)2;
               if (var34 < 0.0) {
                  var26 = var30;
               } else if (var34 > 1.0) {
                  var26 = var32;
               } else {
                  var26 = var30 + (var32 - var30) * var34;
               }

               var26 -= (double)8;
               var26 += (double)var22;
               byte var36 = 2;
               if (var25 > par6 / 2 - var36) {
                  double var37 = (double)((float)(var25 - (par6 / 2 - var36)) / (float)64);
                  if (var37 < 0.0) {
                     var37 = 0.0;
                  }

                  if (var37 > 1.0) {
                     var37 = 1.0;
                  }

                  var26 = var26 * (1.0 - var37) + (double)-3000 * var37;
               }

               var36 = 8;
               if (var25 < var36) {
                  double var50 = (double)((float)(var36 - var25) / ((float)var36 - 1.0F));
                  var26 = var26 * (1.0 - var50) + (double)-30 * var50;
               }

               par1[var12] = var26;
               var12++;
            }
         }
      }

      return par1;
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
      BiomeGenBase var6 = this.endWorld.a_(var4 + 16, var5 + 16);
      var6.decorate(this.endWorld, this.endWorld.rand, var4, var5);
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
      BiomeGenBase var5 = this.endWorld.a_(par2, par4);
      return var5.getSpawnableList(par1);
   }

   @Override
   public ChunkPosition findClosestStructure(World var1, String var2, int var3, int var4, int var5) {
      return null;
   }

   @Override
   public int getLoadedChunkCount() {
      return 0;
   }

   @Override
   public void recreateStructures(int par1, int par2) {
   }
}
