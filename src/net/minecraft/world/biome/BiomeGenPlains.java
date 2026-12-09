package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockFlower;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.world.World;

public class BiomeGenPlains extends BiomeGenBase {
   public boolean field_150628_aC;

   public BiomeGenPlains(int par1) {
      super(par1);
      this.setTemperatureRainfall(0.9391304F * 0.8518519F, 0.20224719F * 1.9777778F);
      this.setHeight(height_LowPlains);
      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityHorse.class, 5, 2, 6));
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.flowersPerChunk = 4;
      this.theBiomeDecorator.grassPerChunk = 10;
   }

   @Override
   public String func_150572_a(Random par1, int par2, int par3, int par4) {
      double var5 = plantNoise.func_151601_a((double)par2 / (double)200, (double)par4 / (double)200);
      if (var5 < -1.6 * 0.5) {
         int var8 = par1.nextInt(4);
         return BlockFlower.field_149859_a[4 + var8];
      } else if (par1.nextInt(3) > 0) {
         int var7 = par1.nextInt(3);
         return var7 == 0 ? "" : (var7 == 1 ? "CB-Client" : "[CB] Created settings");
      } else {
         return "";
      }
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      double var5 = plantNoise.func_151601_a((double)(par3 + 8) / (double)200, (double)(par4 + 8) / (double)200);
      if (var5 < 0.9423077F * -0.8489795753132651) {
         this.theBiomeDecorator.flowersPerChunk = 15;
         this.theBiomeDecorator.grassPerChunk = 5;
      } else {
         this.theBiomeDecorator.flowersPerChunk = 4;
         this.theBiomeDecorator.grassPerChunk = 10;
         genTallFlowers.func_150548_a(2);

         for (int var7 = 0; var7 < 7; var7++) {
            int var8 = par3 + par2.nextInt(16) + 8;
            int var9 = par4 + par2.nextInt(16) + 8;
            int var10 = par2.nextInt(par1.getHeightValue(var8, var9) + 32);
            genTallFlowers.a_(par1, par2, var8, var10, var9);
         }
      }

      if (this.field_150628_aC) {
         genTallFlowers.func_150548_a(0);

         for (int var11 = 0; var11 < 10; var11++) {
            int var12 = par3 + par2.nextInt(16) + 8;
            int var13 = par4 + par2.nextInt(16) + 8;
            int var14 = par2.nextInt(par1.getHeightValue(var12, var13) + 32);
            genTallFlowers.a_(par1, par2, var12, var14, var13);
         }
      }

      super.decorate(par1, par2, par3, par4);
   }

   @Override
   public BiomeGenBase createMutation() {
      BiomeGenPlains var1 = new BiomeGenPlains(this.biomeID + 128);
      var1.setBiomeName("Sunflower Plains");
      var1.field_150628_aC = true;
      var1.setColor(9286496);
      var1.field_150609_ah = 14273354;
      return var1;
   }
}
