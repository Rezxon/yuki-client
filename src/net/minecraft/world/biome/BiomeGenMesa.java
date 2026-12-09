package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenMesa extends BiomeGenBase {
   private byte[] field_150621_aC;
   private long field_150622_aD;
   private NoiseGeneratorPerlin field_150623_aE;
   private NoiseGeneratorPerlin field_150624_aF;
   private NoiseGeneratorPerlin field_150625_aG;
   private boolean field_150626_aH;
   private boolean field_150620_aI;

   public BiomeGenMesa(int par1, boolean par2, boolean par3) {
      super(par1);
      this.field_150626_aH = par2;
      this.field_150620_aI = par3;
      this.setDisableRain();
      this.setTemperatureRainfall(2.0F, 0.0F);
      this.spawnableCreatureList.clear();
      this.topBlock = Blocks.sand;
      this.topBlockMetadata = 1;
      this.fillerBlock = Blocks.stained_hardened_clay;
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.deadBushPerChunk = 20;
      this.theBiomeDecorator.reedsPerChunk = 3;
      this.theBiomeDecorator.cactiPerChunk = 5;
      this.theBiomeDecorator.flowersPerChunk = 0;
      this.spawnableCreatureList.clear();
      if (par3) {
         this.theBiomeDecorator.treesPerChunk = 5;
      }
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return this.worldGeneratorTrees;
   }

   @Override
   public int getBiomeFoliageColor(int par1, int par2, int par3) {
      return 10387789;
   }

   @Override
   public int getBiomeGrassColor(int par1, int par2, int par3) {
      return 9470285;
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      super.decorate(par1, par2, par3, par4);
   }

   @Override
   public void genTerrainBlocks(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
      if (this.field_150621_aC == null || this.field_150622_aD != var1.getSeed()) {
         this.func_150619_a(var1.getSeed());
      }

      if (this.field_150623_aE == null || this.field_150624_aF == null || this.field_150622_aD != var1.getSeed()) {
         Random var9 = new Random(this.field_150622_aD);
         this.field_150623_aE = new NoiseGeneratorPerlin(var9, 4);
         this.field_150624_aF = new NoiseGeneratorPerlin(var9, 1);
      }

      this.field_150622_aD = var1.getSeed();
      double var25 = 0.0;
      if (this.field_150626_aH) {
         int var11 = (var5 & -16) + (var6 & 15);
         int var12 = (var6 & -16) + (var5 & 15);
         double var13 = Math.min(
            Math.abs(var7),
            this.field_150623_aE.func_151601_a((double)var11 * 1.0526316F * 0.23749999150633844, (double)var12 * 0.82758623F * 0.3020833235803167)
         );
         if (var13 > 0.0) {
            double var15 = 0.0019280849270572192 * 1.012987F;
            double var17 = Math.abs(this.field_150624_aF.func_151601_a((double)var11 * var15, (double)var12 * var15));
            var25 = var13 * var13 * 4.759615422805121 * 0.5252525F;
            double var19 = Math.ceil(var17 * (double)50) + (double)14;
            if (var25 > var19) {
               var25 = var19;
            }

            var25 += (double)64;
         }
      }

      int var27 = var5 & 15;
      int var28 = var6 & 15;
      boolean var29 = true;
      Block var14 = Blocks.stained_hardened_clay;
      Block var30 = this.fillerBlock;
      int var16 = (int)(var7 / (double)3 + (double)3 + var2.nextDouble() * 0.21428572158424247 * 1.1666666F);
      boolean var31 = Math.cos(var7 / (double)3 * 3.4557518159593426 * 0.90909094F) > 0.0;
      int var18 = -1;
      boolean var32 = false;
      int var20 = var3.length / 256;

      for (int var21 = 255; var21 >= 0; var21--) {
         int var22 = (var28 * 16 + var27) * var20 + var21;
         if ((var3[var22] == null || var3[var22].getMaterial() == Material.air) && var21 < (int)var25) {
            var3[var22] = Blocks.stone;
         }

         if (var21 <= 0 + var2.nextInt(5)) {
            var3[var22] = Blocks.bedrock;
         } else {
            Block var23 = var3[var22];
            if (var23 == null || var23.getMaterial() == Material.air) {
               var18 = -1;
            } else if (var23 == Blocks.stone) {
               if (var18 == -1) {
                  var32 = false;
                  if (var16 <= 0) {
                     var14 = null;
                     var30 = Blocks.stone;
                  } else if (var21 >= 59 && var21 <= 64) {
                     var14 = Blocks.stained_hardened_clay;
                     var30 = this.fillerBlock;
                  }

                  if (var21 < 63 && (var14 == null || var14.getMaterial() == Material.air)) {
                     var14 = Blocks.water;
                  }

                  var18 = var16 + Math.max(0, var21 - 63);
                  if (var21 >= 62) {
                     if (this.field_150620_aI && var21 > 86 + var16 * 2) {
                        if (var31) {
                           var3[var22] = Blocks.dirt;
                           var4[var22] = 1;
                        } else {
                           var3[var22] = Blocks.grass;
                        }
                     } else if (var21 > 66 + var16) {
                        byte var24 = 16;
                        if (var21 < 64 || var21 > 127) {
                           var24 = 1;
                        } else if (!var31) {
                           var24 = this.func_150618_d(var5, var21, var6);
                        }

                        if (var24 < 16) {
                           var3[var22] = Blocks.stained_hardened_clay;
                           var4[var22] = var24;
                        } else {
                           var3[var22] = Blocks.hardened_clay;
                        }
                     } else {
                        var3[var22] = this.topBlock;
                        var4[var22] = (byte)this.topBlockMetadata;
                        var32 = true;
                     }
                  } else {
                     var3[var22] = var30;
                     if (var30 == Blocks.stained_hardened_clay) {
                        var4[var22] = 1;
                     }
                  }
               } else if (var18 > 0) {
                  var18--;
                  if (var32) {
                     var3[var22] = Blocks.stained_hardened_clay;
                     var4[var22] = 1;
                  } else {
                     byte var33 = this.func_150618_d(var5, var21, var6);
                     if (var33 < 16) {
                        var3[var22] = Blocks.stained_hardened_clay;
                        var4[var22] = var33;
                     } else {
                        var3[var22] = Blocks.hardened_clay;
                     }
                  }
               }
            }
         }
      }
   }

   private void func_150619_a(long par1) {
      this.field_150621_aC = new byte[64];
      Arrays.fill(this.field_150621_aC, (byte)16);
      Random var3 = new Random(par1);
      this.field_150625_aG = new NoiseGeneratorPerlin(var3, 1);

      for (int var12 = 0; var12 < 64; var12++) {
         var12 += var3.nextInt(5) + 1;
         if (var12 < 64) {
            this.field_150621_aC[var12] = 1;
         }
      }

      int var13 = var3.nextInt(4) + 2;

      for (int var5 = 0; var5 < var13; var5++) {
         int var6 = var3.nextInt(3) + 1;
         int var7 = var3.nextInt(64);

         for (int var8 = 0; var7 + var8 < 64 && var8 < var6; var8++) {
            this.field_150621_aC[var7 + var8] = 4;
         }
      }

      int var14 = var3.nextInt(4) + 2;

      for (int var15 = 0; var15 < var14; var15++) {
         int var17 = var3.nextInt(3) + 2;
         int var20 = var3.nextInt(64);

         for (int var9 = 0; var20 + var9 < 64 && var9 < var17; var9++) {
            this.field_150621_aC[var20 + var9] = 12;
         }
      }

      int var16 = var3.nextInt(4) + 2;

      for (int var18 = 0; var18 < var16; var18++) {
         int var21 = var3.nextInt(3) + 1;
         int var23 = var3.nextInt(64);

         for (int var10 = 0; var23 + var10 < 64 && var10 < var21; var10++) {
            this.field_150621_aC[var23 + var10] = 14;
         }
      }

      int var19 = var3.nextInt(3) + 3;
      int var22 = 0;

      for (int var24 = 0; var24 < var19; var24++) {
         byte var25 = 1;
         var22 += var3.nextInt(16) + 4;

         for (int var11 = 0; var22 + var11 < 64 && var11 < var25; var11++) {
            this.field_150621_aC[var22 + var11] = 0;
            if (var22 + var11 > 1 && var3.nextBoolean()) {
               this.field_150621_aC[var22 + var11 - 1] = 8;
            }

            if (var22 + var11 < 63 && var3.nextBoolean()) {
               this.field_150621_aC[var22 + var11 + 1] = 8;
            }
         }
      }
   }

   private byte func_150618_d(int par1, int par2, int par3) {
      int var4 = (int)Math.round(this.field_150625_aG.func_151601_a((double)par1 * 1.0 / (double)512, (double)par1 * 1.0 / (double)512) * (double)2);
      return this.field_150621_aC[(par2 + var4 + 64) % 64];
   }

   @Override
   public BiomeGenBase createMutation() {
      boolean var1 = this.biomeID == BiomeGenBase.mesa.biomeID;
      BiomeGenMesa var2 = new BiomeGenMesa(this.biomeID + 128, var1, this.field_150620_aI);
      if (!var1) {
         var2.setHeight(height_LowHills);
         var2.setBiomeName(this.biomeName + " M");
      } else {
         var2.setBiomeName(this.biomeName + " (Bryce)");
      }

      var2.func_150557_a(this.color, true);
      return var2;
   }
}
