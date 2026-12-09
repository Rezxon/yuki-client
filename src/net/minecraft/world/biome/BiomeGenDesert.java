package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenDesertWells;

public class BiomeGenDesert extends BiomeGenBase {
   public BiomeGenDesert(int par1) {
      super(par1);
      this.spawnableCreatureList.clear();
      this.topBlock = Blocks.sand;
      this.fillerBlock = Blocks.sand;
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.deadBushPerChunk = 2;
      this.theBiomeDecorator.reedsPerChunk = 50;
      this.theBiomeDecorator.cactiPerChunk = 10;
      this.spawnableCreatureList.clear();
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      super.decorate(par1, par2, par3, par4);
      if (par2.nextInt(1000) == 0) {
         int var5 = par3 + par2.nextInt(16) + 8;
         int var6 = par4 + par2.nextInt(16) + 8;
         WorldGenDesertWells var7 = new WorldGenDesertWells();
         var7.a_(par1, par2, var5, par1.getHeightValue(var5, var6) + 1, var6);
      }
   }
}
