package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenFire;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import net.minecraft.world.gen.feature.WorldGenGlowStone1;
import net.minecraft.world.gen.feature.WorldGenGlowStone2;
import net.minecraft.world.gen.feature.WorldGenHellLava;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.structure.MapGenNetherBridge;

public class ChunkProviderHell implements IChunkProvider {
   private Random hellRNG;
   private NoiseGeneratorOctaves netherNoiseGen1;
   private NoiseGeneratorOctaves netherNoiseGen2;
   private NoiseGeneratorOctaves netherNoiseGen3;
   private NoiseGeneratorOctaves slowsandGravelNoiseGen;
   private NoiseGeneratorOctaves netherrackExculsivityNoiseGen;
   public NoiseGeneratorOctaves netherNoiseGen6;
   public NoiseGeneratorOctaves netherNoiseGen7;
   private World worldObj;
   private double[] noiseField;
   public MapGenNetherBridge genNetherBridge = new MapGenNetherBridge();
   private double[] slowsandNoise = new double[256];
   private double[] gravelNoise = new double[256];
   private double[] netherrackExclusivityNoise = new double[256];
   private MapGenBase netherCaveGenerator = new MapGenCavesHell();
   public double[] noiseData1;
   public double[] noiseData2;
   public double[] noiseData3;
   public double[] noiseData4;
   public double[] noiseData5;

   public ChunkProviderHell(World par1, long par2) {
      this.worldObj = par1;
      this.hellRNG = new Random(par2);
      this.netherNoiseGen1 = new NoiseGeneratorOctaves(this.hellRNG, 16);
      this.netherNoiseGen2 = new NoiseGeneratorOctaves(this.hellRNG, 16);
      this.netherNoiseGen3 = new NoiseGeneratorOctaves(this.hellRNG, 8);
      this.slowsandGravelNoiseGen = new NoiseGeneratorOctaves(this.hellRNG, 4);
      this.netherrackExculsivityNoiseGen = new NoiseGeneratorOctaves(this.hellRNG, 4);
      this.netherNoiseGen6 = new NoiseGeneratorOctaves(this.hellRNG, 10);
      this.netherNoiseGen7 = new NoiseGeneratorOctaves(this.hellRNG, 16);
   }

   public void func_147419_a(int par1, int par2, Block[] par3) {
      byte var4 = 4;
      byte var5 = 32;
      int var6 = var4 + 1;
      byte var7 = 17;
      int var8 = var4 + 1;
      this.noiseField = this.initializeNoiseField(this.noiseField, par1 * var4, 0, par2 * var4, var6, var7, var8);

      for (int var9 = 0; var9 < var4; var9++) {
         for (int var10 = 0; var10 < var4; var10++) {
            for (int var11 = 0; var11 < 16; var11++) {
               double var12 = 0.006944444444444444 * 18.0;
               double var14 = this.noiseField[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 0];
               double var16 = this.noiseField[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 0];
               double var18 = this.noiseField[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 0];
               double var20 = this.noiseField[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 0];
               double var22 = (this.noiseField[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 1] - var14) * var12;
               double var24 = (this.noiseField[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 1] - var16) * var12;
               double var26 = (this.noiseField[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 1] - var18) * var12;
               double var28 = (this.noiseField[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 1] - var20) * var12;

               for (int var30 = 0; var30 < 8; var30++) {
                  double var31 = 0.26190478F * 0.9545454028224185;
                  double var33 = var14;
                  double var35 = var16;
                  double var37 = (var18 - var14) * var31;
                  double var39 = (var20 - var16) * var31;

                  for (int var41 = 0; var41 < 4; var41++) {
                     int var42 = var41 + var9 * 4 << 11 | 0 + var10 * 4 << 7 | var11 * 8 + var30;
                     short var43 = 128;
                     double var44 = 0.2968749977881089 * 0.84210527F;
                     double var46 = var33;
                     double var48 = (var35 - var33) * var44;

                     for (int var50 = 0; var50 < 4; var50++) {
                        Block var51 = null;
                        if (var11 * 8 + var30 < var5) {
                           var51 = Blocks.lava;
                        }

                        if (var46 > 0.0) {
                           var51 = Blocks.netherrack;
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

   public void func_147418_b(int par1, int par2, Block[] par3) {
      byte var4 = 64;
      double var5 = 0.060606062F * 0.515624984633178;
      this.slowsandNoise = this.slowsandGravelNoiseGen.generateNoiseOctaves(this.slowsandNoise, par1 * 16, par2 * 16, 0, 16, 16, 1, var5, var5, 1.0);
      this.gravelNoise = this.slowsandGravelNoiseGen.generateNoiseOctaves(this.gravelNoise, par1 * 16, 109, par2 * 16, 16, 1, 16, var5, 1.0, var5);
      this.netherrackExclusivityNoise = this.netherrackExculsivityNoiseGen
         .generateNoiseOctaves(this.netherrackExclusivityNoise, par1 * 16, par2 * 16, 0, 16, 16, 1, var5 * (double)2, var5 * (double)2, var5 * (double)2);

      for (int var7 = 0; var7 < 16; var7++) {
         for (int var8 = 0; var8 < 16; var8++) {
            boolean var9 = this.slowsandNoise[var7 + var8 * 16] + this.hellRNG.nextDouble() * 0.033333335F * 5.999999687075632 > 0.0;
            boolean var10 = this.gravelNoise[var7 + var8 * 16] + this.hellRNG.nextDouble() * 0.12812500477302838 * 1.5609756F > 0.0;
            int var11 = (int)(
               this.netherrackExclusivityNoise[var7 + var8 * 16] / (double)3 + (double)3 + this.hellRNG.nextDouble() * 0.3181818250782235 * 0.78571427F
            );
            int var12 = -1;
            Block var13 = Blocks.netherrack;
            Block var14 = Blocks.netherrack;

            for (int var15 = 127; var15 >= 0; var15--) {
               int var16 = (var8 * 16 + var7) * 128 + var15;
               if (var15 < 127 - this.hellRNG.nextInt(5) && var15 > 0 + this.hellRNG.nextInt(5)) {
                  Block var17 = par3[var16];
                  if (var17 == null || var17.getMaterial() == Material.air) {
                     var12 = -1;
                  } else if (var17 == Blocks.netherrack) {
                     if (var12 == -1) {
                        if (var11 <= 0) {
                           var13 = null;
                           var14 = Blocks.netherrack;
                        } else if (var15 >= var4 - 4 && var15 <= var4 + 1) {
                           var13 = Blocks.netherrack;
                           var14 = Blocks.netherrack;
                           if (var10) {
                              var13 = Blocks.gravel;
                              var14 = Blocks.netherrack;
                           }

                           if (var9) {
                              var13 = Blocks.soul_sand;
                              var14 = Blocks.soul_sand;
                           }
                        }

                        if (var15 < var4 && (var13 == null || var13.getMaterial() == Material.air)) {
                           var13 = Blocks.lava;
                        }

                        var12 = var11;
                        if (var15 >= var4 - 1) {
                           par3[var16] = var13;
                        } else {
                           par3[var16] = var14;
                        }
                     } else if (var12 > 0) {
                        var12--;
                        par3[var16] = var14;
                     }
                  }
               } else {
                  par3[var16] = Blocks.bedrock;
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
      this.hellRNG.setSeed((long)par1 * 341873128712L + (long)par2 * 132897987541L);
      Block[] var3 = new Block[32768];
      this.func_147419_a(par1, par2, var3);
      this.func_147418_b(par1, par2, var3);
      this.netherCaveGenerator.generate(this, this.worldObj, par1, par2, var3);
      this.genNetherBridge.generate(this, this.worldObj, par1, par2, var3);
      Chunk var4 = new Chunk(this.worldObj, var3, par1, par2);
      BiomeGenBase[] var5 = this.worldObj.getWorldChunkManager().loadBlockGeneratorData((BiomeGenBase[])null, par1 * 16, par2 * 16, 16, 16);
      byte[] var6 = var4.getBiomeArray();

      for (int var7 = 0; var7 < var6.length; var7++) {
         var6[var7] = (byte)var5[var7].biomeID;
      }

      var4.resetRelightChecks();
      return var4;
   }

   private double[] initializeNoiseField(double[] par1, int par2, int par3, int par4, int par5, int par6, int par7) {
      if (par1 == null) {
         par1 = new double[par5 * par6 * par7];
      }

      double var8 = 1350.8131748452083 * 0.50666666F;
      double var10 = 19916.38945226073 * 0.10309278F;
      this.noiseData4 = this.netherNoiseGen6.generateNoiseOctaves(this.noiseData4, par2, par3, par4, par5, 1, par7, 1.0, 0.0, 1.0);
      this.noiseData5 = this.netherNoiseGen7.generateNoiseOctaves(this.noiseData5, par2, par3, par4, par5, 1, par7, (double)100, 0.0, (double)100);
      this.noiseData1 = this.netherNoiseGen3
         .generateNoiseOctaves(this.noiseData1, par2, par3, par4, par5, par6, par7, var8 / (double)80, var10 / (double)60, var8 / (double)80);
      this.noiseData2 = this.netherNoiseGen1.generateNoiseOctaves(this.noiseData2, par2, par3, par4, par5, par6, par7, var8, var10, var8);
      this.noiseData3 = this.netherNoiseGen2.generateNoiseOctaves(this.noiseData3, par2, par3, par4, par5, par6, par7, var8, var10, var8);
      int var12 = 0;
      int var13 = 0;
      double[] var14 = new double[par6];

      for (int var15 = 0; var15 < par6; var15++) {
         var14[var15] = Math.cos((double)var15 * 3.7699112741894405 * 0.8333333F * (double)6 / (double)par6) * (double)2;
         double var16 = (double)var15;
         if (var15 > par6 / 2) {
            var16 = (double)(par6 - 1 - var15);
         }

         if (var16 < (double)4) {
            var16 = (double)4 - var16;
            var14[var15] -= var16 * var16 * var16 * (double)10;
         }
      }

      for (int var36 = 0; var36 < par5; var36++) {
         for (int var38 = 0; var38 < par7; var38++) {
            double var17 = (this.noiseData4[var13] + (double)256) / (double)512;
            if (var17 > 1.0) {
               var17 = 1.0;
            }

            double var19 = 0.0;
            double var21 = this.noiseData5[var13] / (double)8000;
            if (var21 < 0.0) {
               var21 = -var21;
            }

            var21 = var21 * (double)3 - (double)3;
            if (var21 < 0.0) {
               var21 /= (double)2;
               if (var21 < (double)-1) {
                  var21 = (double)-1;
               }

               var21 /= 1.7499999739229681 * 0.8F;
               var21 /= (double)2;
               var17 = 0.0;
            } else {
               if (var21 > 1.0) {
                  var21 = 1.0;
               }

               var21 /= (double)6;
            }

            var17 += 0.5454545336321368 * 0.9166667F;
            var21 = var21 * (double)par6 / (double)16;
            var13++;

            for (int var23 = 0; var23 < par6; var23++) {
               double var24 = 0.0;
               double var26 = var14[var23];
               double var28 = this.noiseData2[var12] / (double)512;
               double var30 = this.noiseData3[var12] / (double)512;
               double var32 = (this.noiseData1[var12] / (double)10 + 1.0) / (double)2;
               if (var32 < 0.0) {
                  var24 = var28;
               } else if (var32 > 1.0) {
                  var24 = var30;
               } else {
                  var24 = var28 + (var30 - var28) * var32;
               }

               var24 -= var26;
               if (var23 > par6 - 4) {
                  double var34 = (double)((float)(var23 - (par6 - 4)) / (float)3);
                  var24 = var24 * (1.0 - var34) + (double)-10 * var34;
               }

               if ((double)var23 < var19) {
                  double var47 = (var19 - (double)var23) / (double)4;
                  if (var47 < 0.0) {
                     var47 = 0.0;
                  }

                  if (var47 > 1.0) {
                     var47 = 1.0;
                  }

                  var24 = var24 * (1.0 - var47) + (double)-10 * var47;
               }

               par1[var12] = var24;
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
      this.genNetherBridge.generateStructuresInChunk(this.worldObj, this.hellRNG, par2, par3);

      for (int var6 = 0; var6 < 8; var6++) {
         int var7 = var4 + this.hellRNG.nextInt(16) + 8;
         int var8 = this.hellRNG.nextInt(120) + 4;
         int var9 = var5 + this.hellRNG.nextInt(16) + 8;
         new WorldGenHellLava(Blocks.flowing_lava, false).a_(this.worldObj, this.hellRNG, var7, var8, var9);
      }

      int var13 = this.hellRNG.nextInt(this.hellRNG.nextInt(10) + 1) + 1;

      for (int var15 = 0; var15 < var13; var15++) {
         int var20 = var4 + this.hellRNG.nextInt(16) + 8;
         int var27 = this.hellRNG.nextInt(120) + 4;
         int var10 = var5 + this.hellRNG.nextInt(16) + 8;
         new WorldGenFire().a_(this.worldObj, this.hellRNG, var20, var27, var10);
      }

      var13 = this.hellRNG.nextInt(this.hellRNG.nextInt(10) + 1);

      for (int var16 = 0; var16 < var13; var16++) {
         int var21 = var4 + this.hellRNG.nextInt(16) + 8;
         int var28 = this.hellRNG.nextInt(120) + 4;
         int var34 = var5 + this.hellRNG.nextInt(16) + 8;
         new WorldGenGlowStone1().a_(this.worldObj, this.hellRNG, var21, var28, var34);
      }

      for (int var17 = 0; var17 < 10; var17++) {
         int var22 = var4 + this.hellRNG.nextInt(16) + 8;
         int var29 = this.hellRNG.nextInt(128);
         int var35 = var5 + this.hellRNG.nextInt(16) + 8;
         new WorldGenGlowStone2().a_(this.worldObj, this.hellRNG, var22, var29, var35);
      }

      if (this.hellRNG.nextInt(1) == 0) {
         int var18 = var4 + this.hellRNG.nextInt(16) + 8;
         int var23 = this.hellRNG.nextInt(128);
         int var30 = var5 + this.hellRNG.nextInt(16) + 8;
         new WorldGenFlowers(Blocks.brown_mushroom).a_(this.worldObj, this.hellRNG, var18, var23, var30);
      }

      if (this.hellRNG.nextInt(1) == 0) {
         int var19 = var4 + this.hellRNG.nextInt(16) + 8;
         int var24 = this.hellRNG.nextInt(128);
         int var31 = var5 + this.hellRNG.nextInt(16) + 8;
         new WorldGenFlowers(Blocks.red_mushroom).a_(this.worldObj, this.hellRNG, var19, var24, var31);
      }

      WorldGenMinable var11 = new WorldGenMinable(Blocks.quartz_ore, 13, Blocks.netherrack);

      for (int var25 = 0; var25 < 16; var25++) {
         int var32 = var4 + this.hellRNG.nextInt(16);
         int var36 = this.hellRNG.nextInt(108) + 10;
         int var12 = var5 + this.hellRNG.nextInt(16);
         var11.a_(this.worldObj, this.hellRNG, var32, var36, var12);
      }

      for (int var26 = 0; var26 < 16; var26++) {
         int var33 = var4 + this.hellRNG.nextInt(16);
         int var37 = this.hellRNG.nextInt(108) + 10;
         int var38 = var5 + this.hellRNG.nextInt(16);
         new WorldGenHellLava(Blocks.flowing_lava, true).a_(this.worldObj, this.hellRNG, var33, var37, var38);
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
      return "HellRandomLevelSource";
   }

   @Override
   public List getPossibleCreatures(EnumCreatureType par1, int par2, int par3, int par4) {
      if (par1 == EnumCreatureType.monster) {
         if (this.genNetherBridge.hasStructureAt(par2, par3, par4)) {
            return this.genNetherBridge.A_();
         }

         if (this.genNetherBridge.func_142038_b(par2, par3, par4) && this.worldObj.a_(par2, par3 - 1, par4) == Blocks.nether_brick) {
            return this.genNetherBridge.A_();
         }
      }

      BiomeGenBase var5 = this.worldObj.a_(par2, par4);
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
      this.genNetherBridge.generate(this, this.worldObj, par1, par2, (Block[])null);
   }
}
