package net.minecraft.world;

import net.minecraft.util.Vec3;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderHell;

public class WorldProviderHell extends WorldProvider {
   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerHell(BiomeGenBase.hell, 0.0F);
      this.isHellWorld = true;
      this.hasNoSky = true;
      this.dimensionId = -1;
   }

   @Override
   public Vec3 getFogColor(float par1, float par2) {
      return Vec3.createVectorHelper(0.9361702F * 0.21363636508337722, 1.4285715F * 0.02099999902993443, 3.2857144F * 0.00913043429458864);
   }

   @Override
   public void generateLightBrightnessTable() {
      float var1 = 0.28333333F * 0.3529412F;

      for (int var2 = 0; var2 <= 15; var2++) {
         float var3 = 1.0F - (float)var2 / (float)15;
         this.lightBrightnessTable[var2] = (1.0F - var3) / (var3 * (float)3 + 1.0F) * (1.0F - var1) + var1;
      }
   }

   @Override
   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderHell(this.worldObj, this.worldObj.getSeed());
   }

   @Override
   public boolean isSurfaceWorld() {
      return false;
   }

   @Override
   public boolean canCoordinateBeSpawn(int par1, int par2) {
      return false;
   }

   @Override
   public float calculateCelestialAngle(long par1, float par2) {
      return 4.0F * 0.125F;
   }

   @Override
   public boolean canRespawnHere() {
      return false;
   }

   @Override
   public boolean doesXZShowFog(int par1, int par2) {
      return true;
   }

   @Override
   public String getDimensionName() {
      return "Nether";
   }
}
