package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenIcePath;
import net.minecraft.world.gen.feature.WorldGenIceSpike;
import net.minecraft.world.gen.feature.WorldGenTaiga2;

public class BiomeGenSnow extends BiomeGenBase {
   private boolean field_150615_aC;
   private WorldGenIceSpike field_150616_aD = new WorldGenIceSpike();
   private WorldGenIcePath field_150617_aE = new WorldGenIcePath(4);

   public BiomeGenSnow(int par1, boolean par2) {
      super(par1);
      this.field_150615_aC = par2;
      if (par2) {
         this.topBlock = Blocks.snow;
      }

      this.spawnableCreatureList.clear();
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      if (this.field_150615_aC) {
         for (int var5 = 0; var5 < 3; var5++) {
            int var6 = par3 + par2.nextInt(16) + 8;
            int var7 = par4 + par2.nextInt(16) + 8;
            this.field_150616_aD.a_(par1, par2, var6, par1.getHeightValue(var6, var7), var7);
         }

         for (int var8 = 0; var8 < 2; var8++) {
            int var9 = par3 + par2.nextInt(16) + 8;
            int var10 = par4 + par2.nextInt(16) + 8;
            this.field_150617_aE.a_(par1, par2, var9, par1.getHeightValue(var9, var10), var10);
         }
      }

      super.decorate(par1, par2, par3, par4);
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return new WorldGenTaiga2(false);
   }

   @Override
   public BiomeGenBase createMutation() {
      BiomeGenBase var1 = new BiomeGenSnow(this.biomeID + 128, true)
         .func_150557_a(13828095, true)
         .setBiomeName(this.biomeName + " Spikes")
         .setEnableSnow()
         .setTemperatureRainfall(0.0F, 0.8490566F * 0.5888889F)
         .setHeight(new BiomeGenBase.Height(this.minHeight + 0.9722222F * 0.10285714F, this.maxHeight + 1.0F * 0.1F));
      var1.minHeight = this.minHeight + 0.13146068F * 2.2820513F;
      var1.maxHeight = this.maxHeight + 3.9166667F * 0.10212766F;
      return var1;
   }
}
