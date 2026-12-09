package net.minecraft.world.biome;

import net.minecraft.init.Blocks;

public class BiomeGenStoneBeach extends BiomeGenBase {
   public BiomeGenStoneBeach(int par1) {
      super(par1);
      this.spawnableCreatureList.clear();
      this.topBlock = Blocks.stone;
      this.fillerBlock = Blocks.stone;
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.deadBushPerChunk = 0;
      this.theBiomeDecorator.reedsPerChunk = 0;
      this.theBiomeDecorator.cactiPerChunk = 0;
   }
}
