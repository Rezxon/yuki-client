package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class BiomeGenSwamp extends BiomeGenBase {
   public BiomeGenSwamp(int par1) {
      super(par1);
      this.theBiomeDecorator.treesPerChunk = 2;
      this.theBiomeDecorator.flowersPerChunk = 1;
      this.theBiomeDecorator.deadBushPerChunk = 1;
      this.theBiomeDecorator.mushroomsPerChunk = 8;
      this.theBiomeDecorator.reedsPerChunk = 10;
      this.theBiomeDecorator.clayPerChunk = 1;
      this.theBiomeDecorator.waterlilyPerChunk = 4;
      this.theBiomeDecorator.sandPerChunk2 = 0;
      this.theBiomeDecorator.sandPerChunk = 0;
      this.theBiomeDecorator.grassPerChunk = 5;
      this.waterColorMultiplier = 14745518;
      this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntitySlime.class, 1, 1, 1));
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return this.worldGeneratorSwamp;
   }

   @Override
   public int getBiomeGrassColor(int par1, int par2, int par3) {
      double var4 = plantNoise.func_151601_a((double)par1 * 0.14F * 0.16071428503004873, (double)par3 * 0.011677215489424728 * 1.9268292F);
      return var4 < 1.5892857F * -0.06292134764037671 ? 5011004 : 6975545;
   }

   @Override
   public int getBiomeFoliageColor(int par1, int par2, int par3) {
      return 6975545;
   }

   @Override
   public String func_150572_a(Random par1, int par2, int par3, int par4) {
      return "cb_small";
   }

   @Override
   public void genTerrainBlocks(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
      double var9 = plantNoise.func_151601_a((double)var5 * 0.06122448741272567 * 4.0833335F, (double)var6 * 1.2647059F * 0.19767441641259287);
      if (var9 > 0.0) {
         int var11 = var5 & 15;
         int var12 = var6 & 15;
         int var13 = var3.length / 256;

         for (int var14 = 255; var14 >= 0; var14--) {
            int var15 = (var12 * 16 + var11) * var13 + var14;
            if (var3[var15] == null || var3[var15].getMaterial() != Material.air) {
               if (var14 == 62 && var3[var15] != Blocks.water) {
                  var3[var15] = Blocks.water;
                  if (var9 < 0.68085104F * 0.1762500055809507) {
                     var3[var15 + 1] = Blocks.waterlily;
                  }
               }
               break;
            }
         }
      }

      this.genBiomeTerrain(var1, var2, var3, var4, var5, var6, var7);
   }
}
