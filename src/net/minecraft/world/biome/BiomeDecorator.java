package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenCactus;
import net.minecraft.world.gen.feature.WorldGenClay;
import net.minecraft.world.gen.feature.WorldGenDeadBush;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import net.minecraft.world.gen.feature.WorldGenLiquids;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenPumpkin;
import net.minecraft.world.gen.feature.WorldGenReed;
import net.minecraft.world.gen.feature.WorldGenSand;
import net.minecraft.world.gen.feature.WorldGenWaterlily;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeDecorator {
   public World currentWorld;
   public Random randomGenerator;
   public int chunk_X;
   public int chunk_Z;
   public WorldGenerator clayGen = new WorldGenClay(4);
   public WorldGenerator sandGen = new WorldGenSand(Blocks.sand, 7);
   public WorldGenerator gravelAsSandGen = new WorldGenSand(Blocks.gravel, 6);
   public WorldGenerator dirtGen = new WorldGenMinable(Blocks.dirt, 32);
   public WorldGenerator gravelGen = new WorldGenMinable(Blocks.gravel, 32);
   public WorldGenerator coalGen = new WorldGenMinable(Blocks.coal_ore, 16);
   public WorldGenerator ironGen = new WorldGenMinable(Blocks.iron_ore, 8);
   public WorldGenerator goldGen = new WorldGenMinable(Blocks.gold_ore, 8);
   public WorldGenerator redstoneGen = new WorldGenMinable(Blocks.redstone_ore, 7);
   public WorldGenerator diamondGen = new WorldGenMinable(Blocks.diamond_ore, 7);
   public WorldGenerator lapisGen = new WorldGenMinable(Blocks.lapis_ore, 6);
   public WorldGenFlowers yellowFlowerGen = new WorldGenFlowers(Blocks.yellow_flower);
   public WorldGenerator mushroomBrownGen = new WorldGenFlowers(Blocks.brown_mushroom);
   public WorldGenerator mushroomRedGen = new WorldGenFlowers(Blocks.red_mushroom);
   public WorldGenerator bigMushroomGen = new WorldGenBigMushroom();
   public WorldGenerator reedGen = new WorldGenReed();
   public WorldGenerator cactusGen = new WorldGenCactus();
   public WorldGenerator waterlilyGen = new WorldGenWaterlily();
   public int waterlilyPerChunk;
   public int treesPerChunk;
   public int flowersPerChunk = 2;
   public int grassPerChunk = 1;
   public int deadBushPerChunk;
   public int mushroomsPerChunk;
   public int reedsPerChunk;
   public int cactiPerChunk;
   public int sandPerChunk = 1;
   public int sandPerChunk2 = 3;
   public int clayPerChunk = 1;
   public int bigMushroomsPerChunk;
   public boolean generateLakes = true;

   public void decorateChunk(World var1, Random var2, BiomeGenBase var3, int var4, int var5) {
      if (this.currentWorld != null) {
         throw new RuntimeException("Already decorating!!");
      } else {
         this.currentWorld = var1;
         this.randomGenerator = var2;
         this.chunk_X = var4;
         this.chunk_Z = var5;
         this.genDecorations(var3);
         this.currentWorld = null;
         this.randomGenerator = null;
      }
   }

   public void genDecorations(BiomeGenBase var1) {
      this.generateOres();

      for (int var2 = 0; var2 < this.sandPerChunk2; var2++) {
         int var3 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var4 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         this.sandGen.a_(this.currentWorld, this.randomGenerator, var3, this.currentWorld.getTopSolidOrLiquidBlock(var3, var4), var4);
      }

      for (int var70 = 0; var70 < this.clayPerChunk; var70++) {
         int var3 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var4 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         this.clayGen.a_(this.currentWorld, this.randomGenerator, var3, this.currentWorld.getTopSolidOrLiquidBlock(var3, var4), var4);
      }

      for (int var71 = 0; var71 < this.sandPerChunk; var71++) {
         int var3 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var4 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         this.gravelAsSandGen.a_(this.currentWorld, this.randomGenerator, var3, this.currentWorld.getTopSolidOrLiquidBlock(var3, var4), var4);
      }

      int var72 = this.treesPerChunk;
      if (this.randomGenerator.nextInt(10) == 0) {
         var72++;
      }

      for (int var3 = 0; var3 < var72; var3++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var6 = this.currentWorld.getHeightValue(var4, var5);
         WorldGenAbstractTree var7 = var1.func_150567_a(this.randomGenerator);
         var7.setScale(1.0, 1.0, 1.0);
         if (var7.a_(this.currentWorld, this.randomGenerator, var4, var6, var5)) {
            var7.func_150524_b(this.currentWorld, this.randomGenerator, var4, var6, var5);
         }
      }

      for (int var56 = 0; var56 < this.bigMushroomsPerChunk; var56++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         this.bigMushroomGen.a_(this.currentWorld, this.randomGenerator, var4, this.currentWorld.getHeightValue(var4, var5), var5);
      }

      for (int var57 = 0; var57 < this.flowersPerChunk; var57++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var6;
         int var5;
         String var9 = var1.func_150572_a(
            this.randomGenerator,
            var4,
            var6 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var4, var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8) + 32),
            var5
         );
         BlockFlower var8 = BlockFlower.func_149857_e(var9);
         if (var8 != null && var8.getMaterial() != Material.air) {
            this.yellowFlowerGen.func_150550_a(var8, BlockFlower.func_149856_f(var9));
            this.yellowFlowerGen.a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
         }
      }

      for (int var58 = 0; var58 < this.grassPerChunk; var58++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var6 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var4, var5) * 2);
         WorldGenerator var10 = var1.getRandomWorldGenForGrass(this.randomGenerator);
         var10.a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
      }

      for (int var59 = 0; var59 < this.deadBushPerChunk; var59++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var6 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var4, var5) * 2);
         new WorldGenDeadBush(Blocks.deadbush).a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
      }

      for (int var60 = 0; var60 < this.waterlilyPerChunk; var60++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var6 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var4, var5) * 2);

         while (var6 > 0 && this.currentWorld.isAirBlock(var4, var6 - 1, var5)) {
            var6--;
         }

         this.waterlilyGen.a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
      }

      for (int var61 = 0; var61 < this.mushroomsPerChunk; var61++) {
         if (this.randomGenerator.nextInt(4) == 0) {
            int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            int var6 = this.currentWorld.getHeightValue(var4, var5);
            this.mushroomBrownGen.a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
         }

         if (this.randomGenerator.nextInt(8) == 0) {
            int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            int var6 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var4, var5) * 2);
            this.mushroomRedGen.a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
         }
      }

      if (this.randomGenerator.nextInt(4) == 0) {
         int var62 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var4 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var62, var4) * 2);
         this.mushroomBrownGen.a_(this.currentWorld, this.randomGenerator, var62, var5, var4);
      }

      if (this.randomGenerator.nextInt(8) == 0) {
         int var63 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var4 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var63, var4) * 2);
         this.mushroomRedGen.a_(this.currentWorld, this.randomGenerator, var63, var5, var4);
      }

      for (int var64 = 0; var64 < this.reedsPerChunk; var64++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var6 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var4, var5) * 2);
         this.reedGen.a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
      }

      for (int var65 = 0; var65 < 10; var65++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var6 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var4, var5) * 2);
         this.reedGen.a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
      }

      if (this.randomGenerator.nextInt(32) == 0) {
         int var66 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var4 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var66, var4) * 2);
         new WorldGenPumpkin().a_(this.currentWorld, this.randomGenerator, var66, var5, var4);
      }

      for (int var67 = 0; var67 < this.cactiPerChunk; var67++) {
         int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var5 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var6 = this.randomGenerator.nextInt(this.currentWorld.getHeightValue(var4, var5) * 2);
         this.cactusGen.a_(this.currentWorld, this.randomGenerator, var4, var6, var5);
      }

      if (this.generateLakes) {
         for (int var68 = 0; var68 < 50; var68++) {
            int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int var5 = this.randomGenerator.nextInt(this.randomGenerator.nextInt(248) + 8);
            int var6 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            new WorldGenLiquids(Blocks.flowing_water).a_(this.currentWorld, this.randomGenerator, var4, var5, var6);
         }

         for (int var69 = 0; var69 < 20; var69++) {
            int var4 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int var5 = this.randomGenerator.nextInt(this.randomGenerator.nextInt(this.randomGenerator.nextInt(240) + 8) + 8);
            int var6 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            new WorldGenLiquids(Blocks.flowing_lava).a_(this.currentWorld, this.randomGenerator, var4, var5, var6);
         }
      }
   }

   public void genStandardOre1(int par1, WorldGenerator par2, int par3, int par4) {
      for (int var5 = 0; var5 < par1; var5++) {
         int var6 = this.chunk_X + this.randomGenerator.nextInt(16);
         int var7 = this.randomGenerator.nextInt(par4 - par3) + par3;
         int var8 = this.chunk_Z + this.randomGenerator.nextInt(16);
         par2.a_(this.currentWorld, this.randomGenerator, var6, var7, var8);
      }
   }

   public void genStandardOre2(int par1, WorldGenerator par2, int par3, int par4) {
      for (int var5 = 0; var5 < par1; var5++) {
         int var6 = this.chunk_X + this.randomGenerator.nextInt(16);
         int var7 = this.randomGenerator.nextInt(par4) + this.randomGenerator.nextInt(par4) + (par3 - par4);
         int var8 = this.chunk_Z + this.randomGenerator.nextInt(16);
         par2.a_(this.currentWorld, this.randomGenerator, var6, var7, var8);
      }
   }

   public void generateOres() {
      this.genStandardOre1(20, this.dirtGen, 0, 256);
      this.genStandardOre1(10, this.gravelGen, 0, 256);
      this.genStandardOre1(20, this.coalGen, 0, 128);
      this.genStandardOre1(20, this.ironGen, 0, 64);
      this.genStandardOre1(2, this.goldGen, 0, 32);
      this.genStandardOre1(8, this.redstoneGen, 0, 16);
      this.genStandardOre1(1, this.diamondGen, 0, 16);
      this.genStandardOre2(1, this.lapisGen, 16, 16);
   }
}
