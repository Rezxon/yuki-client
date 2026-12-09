package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenSavannaTree;

public class BiomeGenSavanna extends BiomeGenBase {
   private static final WorldGenSavannaTree field_150627_aC = new WorldGenSavannaTree(false);

   public BiomeGenSavanna(int par1) {
      super(par1);
      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityHorse.class, 1, 2, 6));
      this.theBiomeDecorator.treesPerChunk = 1;
      this.theBiomeDecorator.flowersPerChunk = 4;
      this.theBiomeDecorator.grassPerChunk = 20;
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return (WorldGenAbstractTree)(par1.nextInt(5) > 0 ? field_150627_aC : this.worldGeneratorTrees);
   }

   @Override
   public BiomeGenBase createMutation() {
      BiomeGenSavanna.Mutated var1 = new BiomeGenSavanna.Mutated(this.biomeID + 128, this);
      var1.temperature = (this.temperature + 1.0F) * 0.475F * 1.0526316F;
      var1.minHeight = this.minHeight * 0.3670886F * 1.362069F + 0.9368421F * 0.32022473F;
      var1.maxHeight = this.maxHeight * 4.2727275F * 0.11702127F + 12.400001F * 0.09677419F;
      return var1;
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      genTallFlowers.func_150548_a(2);

      for (int var5 = 0; var5 < 7; var5++) {
         int var6 = par3 + par2.nextInt(16) + 8;
         int var7 = par4 + par2.nextInt(16) + 8;
         int var8 = par2.nextInt(par1.getHeightValue(var6, var7) + 32);
         genTallFlowers.a_(par1, par2, var6, var8, var7);
      }

      super.decorate(par1, par2, par3, par4);
   }

   public static class Mutated extends BiomeGenMutated {
      public Mutated(int par1, BiomeGenBase par2) {
         super(par1, par2);
         this.theBiomeDecorator.treesPerChunk = 2;
         this.theBiomeDecorator.flowersPerChunk = 2;
         this.theBiomeDecorator.grassPerChunk = 5;
      }

      @Override
      public void genTerrainBlocks(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
         this.topBlock = Blocks.grass;
         this.topBlockMetadata = 0;
         this.fillerBlock = Blocks.dirt;
         if (var7 > 0.90804595F * 1.9272152523981287) {
            this.topBlock = Blocks.stone;
            this.fillerBlock = Blocks.stone;
         } else if (var7 > -1.8500000827014482 * 0.27027026F) {
            this.topBlock = Blocks.dirt;
            this.topBlockMetadata = 1;
         }

         this.genBiomeTerrain(var1, var2, var3, var4, var5, var6, var7);
      }

      @Override
      public void decorate(World par1, Random par2, int par3, int par4) {
         this.theBiomeDecorator.decorateChunk(par1, par2, this, par3, par4);
      }
   }
}
