package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBlockBlob;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenTaiga1;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenTaiga extends BiomeGenBase {
   private static final WorldGenTaiga1 field_150639_aC = new WorldGenTaiga1();
   private static final WorldGenTaiga2 field_150640_aD = new WorldGenTaiga2(false);
   private static final WorldGenMegaPineTree field_150641_aE = new WorldGenMegaPineTree(false, false);
   private static final WorldGenMegaPineTree field_150642_aF = new WorldGenMegaPineTree(false, true);
   private static final WorldGenBlockBlob field_150643_aG = new WorldGenBlockBlob(Blocks.mossy_cobblestone, 0);
   private int field_150644_aH;

   public BiomeGenTaiga(int par1, int par2) {
      super(par1);
      this.field_150644_aH = par2;
      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityWolf.class, 8, 4, 4));
      this.theBiomeDecorator.treesPerChunk = 10;
      if (par2 != 1 && par2 != 2) {
         this.theBiomeDecorator.grassPerChunk = 1;
         this.theBiomeDecorator.mushroomsPerChunk = 1;
      } else {
         this.theBiomeDecorator.grassPerChunk = 7;
         this.theBiomeDecorator.deadBushPerChunk = 1;
         this.theBiomeDecorator.mushroomsPerChunk = 3;
      }
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return (WorldGenAbstractTree)((this.field_150644_aH == 1 || this.field_150644_aH == 2) && par1.nextInt(3) == 0
         ? (this.field_150644_aH != 2 && par1.nextInt(13) != 0 ? field_150641_aE : field_150642_aF)
         : (par1.nextInt(3) == 0 ? field_150639_aC : field_150640_aD));
   }

   @Override
   public WorldGenerator getRandomWorldGenForGrass(Random par1) {
      return par1.nextInt(5) > 0 ? new WorldGenTallGrass(Blocks.tallgrass, 2) : new WorldGenTallGrass(Blocks.tallgrass, 1);
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      if (this.field_150644_aH == 1 || this.field_150644_aH == 2) {
         int var5 = par2.nextInt(3);

         for (int var6 = 0; var6 < var5; var6++) {
            int var7 = par3 + par2.nextInt(16) + 8;
            int var8 = par4 + par2.nextInt(16) + 8;
            int var9 = par1.getHeightValue(var7, var8);
            field_150643_aG.a_(par1, par2, var7, var9, var8);
         }
      }

      genTallFlowers.func_150548_a(3);

      for (int var10 = 0; var10 < 7; var10++) {
         int var11 = par3 + par2.nextInt(16) + 8;
         int var12 = par4 + par2.nextInt(16) + 8;
         int var13 = par2.nextInt(par1.getHeightValue(var11, var12) + 32);
         genTallFlowers.a_(par1, par2, var11, var13, var12);
      }

      super.decorate(par1, par2, par3, par4);
   }

   @Override
   public void genTerrainBlocks(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
      if (this.field_150644_aH == 1 || this.field_150644_aH == 2) {
         this.topBlock = Blocks.grass;
         this.topBlockMetadata = 0;
         this.fillerBlock = Blocks.dirt;
         if (var7 > 0.6451613F * 2.712500080838802) {
            this.topBlock = Blocks.dirt;
            this.topBlockMetadata = 1;
         } else if (var7 > 1.0754716F * -0.8833333813656169) {
            this.topBlock = Blocks.dirt;
            this.topBlockMetadata = 2;
         }
      }

      this.genBiomeTerrain(var1, var2, var3, var4, var5, var6, var7);
   }

   @Override
   public BiomeGenBase createMutation() {
      return this.biomeID == BiomeGenBase.megaTaiga.biomeID
         ? new BiomeGenTaiga(this.biomeID + 128, 2)
            .func_150557_a(5858897, true)
            .setBiomeName("Mega Spruce Taiga")
            .func_76733_a(5159473)
            .setTemperatureRainfall(79.0F * 0.003164557F, 1.09375F * 0.73142856F)
            .setHeight(new BiomeGenBase.Height(this.minHeight, this.maxHeight))
         : super.createMutation();
   }
}
