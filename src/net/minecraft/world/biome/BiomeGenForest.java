package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockFlower;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenCanopyTree;
import net.minecraft.world.gen.feature.WorldGenForest;

public class BiomeGenForest extends BiomeGenBase {
   private int field_150632_aF;
   public static final WorldGenForest field_150629_aC = new WorldGenForest(false, true);
   public static final WorldGenForest field_150630_aD = new WorldGenForest(false, false);
   public static final WorldGenCanopyTree field_150631_aE = new WorldGenCanopyTree(false);

   public BiomeGenForest(int par1, int par2) {
      super(par1);
      this.field_150632_aF = par2;
      this.theBiomeDecorator.treesPerChunk = 10;
      this.theBiomeDecorator.grassPerChunk = 2;
      if (this.field_150632_aF == 1) {
         this.theBiomeDecorator.treesPerChunk = 6;
         this.theBiomeDecorator.flowersPerChunk = 100;
         this.theBiomeDecorator.grassPerChunk = 1;
      }

      this.func_76733_a(5159473);
      this.setTemperatureRainfall(0.7F, 0.8F);
      if (this.field_150632_aF == 2) {
         this.field_150609_ah = 353825;
         this.color = 3175492;
         this.setTemperatureRainfall(0.6F, 0.6F);
      }

      if (this.field_150632_aF == 0) {
         this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityWolf.class, 5, 4, 4));
      }

      if (this.field_150632_aF == 3) {
         this.theBiomeDecorator.treesPerChunk = -999;
      }
   }

   @Override
   public BiomeGenBase func_150557_a(int par1, boolean par2) {
      if (this.field_150632_aF == 2) {
         this.field_150609_ah = 353825;
         this.color = par1;
         if (par2) {
            this.field_150609_ah = (this.field_150609_ah & 16711422) >> 1;
         }

         return this;
      } else {
         return super.func_150557_a(par1, par2);
      }
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return (WorldGenAbstractTree)(this.field_150632_aF == 3 && par1.nextInt(3) > 0
         ? field_150631_aE
         : (this.field_150632_aF != 2 && par1.nextInt(5) != 0 ? this.worldGeneratorTrees : field_150630_aD));
   }

   @Override
   public String func_150572_a(Random par1, int par2, int par3, int par4) {
      if (this.field_150632_aF == 1) {
         double var5 = MathHelper.clamp_double((1.0 + plantNoise.func_151601_a((double)par2 / 48.0, (double)par4 / 48.0)) / 2.0, 0.0, 0.9999);
         int var7 = (int)(var5 * (double)BlockFlower.field_149859_a.length);
         if (var7 == 1) {
            var7 = 0;
         }

         return BlockFlower.field_149859_a[var7];
      } else {
         return super.func_150572_a(par1, par2, par3, par4);
      }
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      if (this.field_150632_aF == 3) {
         for (int var5 = 0; var5 < 4; var5++) {
            for (int var6 = 0; var6 < 4; var6++) {
               int var7 = par3 + var5 * 4 + 1 + 8 + par2.nextInt(3);
               int var8 = par4 + var6 * 4 + 1 + 8 + par2.nextInt(3);
               int var9 = par1.getHeightValue(var7, var8);
               if (par2.nextInt(20) == 0) {
                  WorldGenBigMushroom var10 = new WorldGenBigMushroom();
                  var10.a_(par1, par2, var7, var9, var8);
               } else {
                  WorldGenAbstractTree var17 = this.func_150567_a(par2);
                  var17.setScale(1.0, 1.0, 1.0);
                  if (var17.a_(par1, par2, var7, var9, var8)) {
                     var17.func_150524_b(par1, par2, var7, var9, var8);
                  }
               }
            }
         }
      }

      int var12 = par2.nextInt(5) - 3;
      if (this.field_150632_aF == 1) {
         var12 += 2;
      }

      for (int var13 = 0; var13 < var12; var13++) {
         int var14 = par2.nextInt(3);
         if (var14 == 0) {
            genTallFlowers.func_150548_a(1);
         } else if (var14 == 1) {
            genTallFlowers.func_150548_a(4);
         } else if (var14 == 2) {
            genTallFlowers.func_150548_a(5);
         }

         for (int var15 = 0; var15 < 5; var15++) {
            int var16 = par3 + par2.nextInt(16) + 8;
            int var18 = par4 + par2.nextInt(16) + 8;
            int var11 = par2.nextInt(par1.getHeightValue(var16, var18) + 32);
            if (genTallFlowers.a_(par1, par2, var16, var11, var18)) {
               break;
            }
         }
      }

      super.decorate(par1, par2, par3, par4);
   }

   @Override
   public int getBiomeGrassColor(int par1, int par2, int par3) {
      int var4 = super.getBiomeGrassColor(par1, par2, par3);
      return this.field_150632_aF == 3 ? (var4 & 16711422) + 2634762 >> 1 : var4;
   }

   @Override
   public BiomeGenBase createMutation() {
      if (this.biomeID == BiomeGenBase.forest.biomeID) {
         BiomeGenForest var1 = new BiomeGenForest(this.biomeID + 128, 1);
         var1.setHeight(new BiomeGenBase.Height(this.minHeight, this.maxHeight + 0.2F));
         var1.setBiomeName("Flower Forest");
         var1.func_150557_a(6976549, true);
         var1.func_76733_a(8233509);
         return var1;
      } else {
         return this.biomeID != BiomeGenBase.birchForest.biomeID && this.biomeID != BiomeGenBase.birchForestHills.biomeID
            ? new BiomeGenMutated(this.biomeID + 128, this) {
               @Override
               public void decorate(World par1, Random par2, int par3, int par4) {
                  this.baseBiome.decorate(par1, par2, par3, par4);
               }
            }
            : new BiomeGenMutated(this.biomeID + 128, this) {
               @Override
               public WorldGenAbstractTree func_150567_a(Random par1) {
                  return par1.nextBoolean() ? BiomeGenForest.field_150629_aC : BiomeGenForest.field_150630_aD;
               }
            };
      }
   }
}
