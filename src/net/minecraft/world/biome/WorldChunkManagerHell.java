package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.world.ChunkPosition;

public class WorldChunkManagerHell extends WorldChunkManager {
   private BiomeGenBase biomeGenerator;
   private float rainfall;

   public WorldChunkManagerHell(BiomeGenBase par1, float par2) {
      this.biomeGenerator = par1;
      this.rainfall = par2;
   }

   @Override
   public BiomeGenBase getBiomeGenAt(int par1, int par2) {
      return this.biomeGenerator;
   }

   @Override
   public BiomeGenBase[] getBiomesForGeneration(BiomeGenBase[] var1, int var2, int var3, int var4, int var5) {
      if (var1 == null || var1.length < var4 * var5) {
         var1 = new BiomeGenBase[var4 * var5];
      }

      Arrays.fill(var1, 0, var4 * var5, this.biomeGenerator);
      return var1;
   }

   @Override
   public float[] getRainfall(float[] par1, int par2, int par3, int par4, int par5) {
      if (par1 == null || par1.length < par4 * par5) {
         par1 = new float[par4 * par5];
      }

      Arrays.fill(par1, 0, par4 * par5, this.rainfall);
      return par1;
   }

   @Override
   public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] var1, int var2, int var3, int var4, int var5) {
      if (var1 == null || var1.length < var4 * var5) {
         var1 = new BiomeGenBase[var4 * var5];
      }

      Arrays.fill(var1, 0, var4 * var5, this.biomeGenerator);
      return var1;
   }

   @Override
   public BiomeGenBase[] getBiomeGenAt(BiomeGenBase[] par1, int par2, int par3, int par4, int par5, boolean par6) {
      return this.loadBlockGeneratorData(par1, par2, par3, par4, par5);
   }

   @Override
   public ChunkPosition findBiomePosition(int var1, int var2, int var3, List var4, Random var5) {
      return var4.contains(this.biomeGenerator)
         ? new ChunkPosition(var1 - var3 + var5.nextInt(var3 * 2 + 1), 0, var2 - var3 + var5.nextInt(var3 * 2 + 1))
         : null;
   }

   @Override
   public boolean areBiomesViable(int par1, int par2, int par3, List par4) {
      return par4.contains(this.biomeGenerator);
   }
}
