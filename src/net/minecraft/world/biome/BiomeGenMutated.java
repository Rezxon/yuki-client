package net.minecraft.world.biome;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenMutated extends BiomeGenBase {
   public BiomeGenBase baseBiome;

   public BiomeGenMutated(int par1, BiomeGenBase par2) {
      super(par1);
      this.baseBiome = par2;
      this.func_150557_a(par2.color, true);
      this.biomeName = par2.biomeName + " M";
      this.topBlock = par2.topBlock;
      this.fillerBlock = par2.fillerBlock;
      this.fillerBlockMetadata = par2.fillerBlockMetadata;
      this.minHeight = par2.minHeight;
      this.maxHeight = par2.maxHeight;
      this.temperature = par2.temperature;
      this.rainfall = par2.rainfall;
      this.waterColorMultiplier = par2.waterColorMultiplier;
      this.enableSnow = par2.enableSnow;
      this.enableRain = par2.enableRain;
      this.spawnableCreatureList = new ArrayList(par2.spawnableCreatureList);
      this.spawnableMonsterList = new ArrayList(par2.spawnableMonsterList);
      this.spawnableCaveCreatureList = new ArrayList(par2.spawnableCaveCreatureList);
      this.spawnableWaterCreatureList = new ArrayList(par2.spawnableWaterCreatureList);
      this.temperature = par2.temperature;
      this.rainfall = par2.rainfall;
      this.minHeight = par2.minHeight + 0.017307693F * 5.7777777F;
      this.maxHeight = par2.maxHeight + 0.51282054F * 0.39F;
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      this.baseBiome.theBiomeDecorator.decorateChunk(par1, par2, this, par3, par4);
   }

   @Override
   public void genTerrainBlocks(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
      this.baseBiome.genTerrainBlocks(var1, var2, var3, var4, var5, var6, var7);
   }

   @Override
   public float getSpawningChance() {
      return this.baseBiome.getSpawningChance();
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return this.baseBiome.func_150567_a(par1);
   }

   @Override
   public int getBiomeFoliageColor(int par1, int par2, int par3) {
      return this.baseBiome.getBiomeFoliageColor(par1, par2, par2);
   }

   @Override
   public int getBiomeGrassColor(int par1, int par2, int par3) {
      return this.baseBiome.getBiomeGrassColor(par1, par2, par2);
   }

   @Override
   public Class getBiomeClass() {
      return this.baseBiome.getBiomeClass();
   }

   @Override
   public boolean isEqualTo(BiomeGenBase var1) {
      return this.baseBiome.isEqualTo(var1);
   }

   @Override
   public BiomeGenBase.TempCategory getTempCategory() {
      return this.baseBiome.getTempCategory();
   }
}
