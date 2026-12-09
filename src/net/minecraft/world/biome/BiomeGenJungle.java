package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMelon;
import net.minecraft.world.gen.feature.WorldGenShrub;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenVines;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenJungle extends BiomeGenBase {
   private boolean field_150614_aC;

   public BiomeGenJungle(int par1, boolean par2) {
      super(par1);
      this.field_150614_aC = par2;
      if (par2) {
         this.theBiomeDecorator.treesPerChunk = 2;
      } else {
         this.theBiomeDecorator.treesPerChunk = 50;
      }

      this.theBiomeDecorator.grassPerChunk = 25;
      this.theBiomeDecorator.flowersPerChunk = 4;
      if (!par2) {
         this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntityOcelot.class, 2, 1, 1));
      }

      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityChicken.class, 10, 4, 4));
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return (WorldGenAbstractTree)(par1.nextInt(10) == 0
         ? this.worldGeneratorBigTree
         : (
            par1.nextInt(2) == 0
               ? new WorldGenShrub(3, 0)
               : (
                  !this.field_150614_aC && par1.nextInt(3) == 0
                     ? new WorldGenMegaJungle(false, 10, 20, 3, 3)
                     : new WorldGenTrees(false, 4 + par1.nextInt(7), 3, 3, true)
               )
         ));
   }

   @Override
   public WorldGenerator getRandomWorldGenForGrass(Random par1) {
      return par1.nextInt(4) == 0 ? new WorldGenTallGrass(Blocks.tallgrass, 2) : new WorldGenTallGrass(Blocks.tallgrass, 1);
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      super.decorate(par1, par2, par3, par4);
      int var5 = par3 + par2.nextInt(16) + 8;
      int var6 = par4 + par2.nextInt(16) + 8;
      int var7 = par2.nextInt(par1.getHeightValue(var5, var6) * 2);
      new WorldGenMelon().a_(par1, par2, var5, var7, var6);
      WorldGenVines var8 = new WorldGenVines();

      for (int var11 = 0; var11 < 50; var11++) {
         var7 = par3 + par2.nextInt(16) + 8;
         short var9 = 128;
         int var10 = par4 + par2.nextInt(16) + 8;
         var8.a_(par1, par2, var7, var9, var10);
      }
   }
}
