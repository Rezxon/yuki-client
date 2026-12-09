package net.minecraft.world.biome;

import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.init.Blocks;
import net.minecraft.world.gen.feature.WorldGenSpikes;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeEndDecorator extends BiomeDecorator {
   public WorldGenerator spikeGen = new WorldGenSpikes(Blocks.end_stone);

   @Override
   public void genDecorations(BiomeGenBase var1) {
      this.generateOres();
      if (this.randomGenerator.nextInt(5) == 0) {
         int var2 = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int var3 = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int var4 = this.currentWorld.getTopSolidOrLiquidBlock(var2, var3);
         this.spikeGen.a_(this.currentWorld, this.randomGenerator, var2, var4, var3);
      }

      if (this.chunk_X == 0 && this.chunk_Z == 0) {
         EntityDragon var5 = new EntityDragon(this.currentWorld);
         var5.setLocationAndAngles(0.0, (double)128, 0.0, this.randomGenerator.nextFloat() * (float)360, 0.0F);
         this.currentWorld.spawnEntityInWorld(var5);
      }
   }
}
