package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenHills extends BiomeGenBase {
   private WorldGenerator theWorldGenerator = new WorldGenMinable(Blocks.monster_egg, 8);
   private WorldGenTaiga2 field_150634_aD = new WorldGenTaiga2(false);
   private int field_150635_aE = 0;
   private int field_150636_aF = 1;
   private int field_150637_aG = 2;
   private int field_150638_aH = this.field_150635_aE;

   public BiomeGenHills(int par1, boolean par2) {
      super(par1);
      if (par2) {
         this.theBiomeDecorator.treesPerChunk = 3;
         this.field_150638_aH = this.field_150636_aF;
      }
   }

   @Override
   public WorldGenAbstractTree func_150567_a(Random par1) {
      return (WorldGenAbstractTree)(par1.nextInt(3) > 0 ? this.field_150634_aD : super.func_150567_a(par1));
   }

   @Override
   public void decorate(World par1, Random par2, int par3, int par4) {
      super.decorate(par1, par2, par3, par4);
      int var5 = 3 + par2.nextInt(6);

      for (int var6 = 0; var6 < var5; var6++) {
         int var7 = par3 + par2.nextInt(16);
         int var8 = par2.nextInt(28) + 4;
         int var9 = par4 + par2.nextInt(16);
         if (par1.a_(var7, var8, var9) == Blocks.stone) {
            par1.setBlock(var7, var8, var9, Blocks.emerald_ore, 0, 2);
         }
      }

      for (int var10 = 0; var10 < 7; var10++) {
         int var11 = par3 + par2.nextInt(16);
         int var12 = par2.nextInt(64);
         int var13 = par4 + par2.nextInt(16);
         this.theWorldGenerator.a_(par1, par2, var11, var12, var13);
      }
   }

   @Override
   public void genTerrainBlocks(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
      this.topBlock = Blocks.grass;
      this.topBlockMetadata = 0;
      this.fillerBlock = Blocks.dirt;
      if ((var7 < -1.0 || var7 > 2.0) && this.field_150638_aH == this.field_150637_aG) {
         this.topBlock = Blocks.gravel;
         this.fillerBlock = Blocks.gravel;
      } else if (var7 > 1.0 && this.field_150638_aH != this.field_150636_aF) {
         this.topBlock = Blocks.stone;
         this.fillerBlock = Blocks.stone;
      }

      this.genBiomeTerrain(var1, var2, var3, var4, var5, var6, var7);
   }

   private BiomeGenHills mutateHills(BiomeGenBase var1) {
      this.field_150638_aH = this.field_150637_aG;
      this.func_150557_a(var1.color, true);
      this.setBiomeName(var1.biomeName + " M");
      this.setHeight(new BiomeGenBase.Height(var1.minHeight, var1.maxHeight));
      this.setTemperatureRainfall(var1.temperature, var1.rainfall);
      return this;
   }

   @Override
   public BiomeGenBase createMutation() {
      return new BiomeGenHills(this.biomeID + 128, false).mutateHills(this);
   }
}
