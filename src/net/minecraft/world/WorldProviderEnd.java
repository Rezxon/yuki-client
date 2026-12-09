package net.minecraft.world;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderEnd;

public class WorldProviderEnd extends WorldProvider {
   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerHell(BiomeGenBase.sky, 0.0F);
      this.dimensionId = 1;
      this.hasNoSky = true;
   }

   @Override
   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderEnd(this.worldObj, this.worldObj.getSeed());
   }

   @Override
   public float calculateCelestialAngle(long par1, float par2) {
      return 0.0F;
   }

   @Override
   public float[] calcSunriseSunsetColors(float par1, float par2) {
      return null;
   }

   @Override
   public Vec3 getFogColor(float par1, float par2) {
      int var3 = 10518688;
      float var4 = MathHelper.cos(par1 * 9.561369F * 0.32857144F * 2.0F) * 2.0F + 2.6486487F * 0.18877551F;
      if (var4 < 0.0F) {
         var4 = 0.0F;
      }

      if (var4 > 1.0F) {
         var4 = 1.0F;
      }

      float var5 = (float)(var3 >> 16 & 0xFF) / (float)255;
      float var6 = (float)(var3 >> 8 & 0xFF) / (float)255;
      float var7 = (float)(var3 & 0xFF) / (float)255;
      var5 *= var4 * 0.0F + 9.75F * 0.015384615F;
      var6 *= var4 * 0.0F + 10.5F * 0.014285715F;
      var7 *= var4 * 0.0F + 0.2F * 0.75F;
      return Vec3.createVectorHelper((double)var5, (double)var6, (double)var7);
   }

   @Override
   public boolean isSkyColored() {
      return false;
   }

   @Override
   public boolean canRespawnHere() {
      return false;
   }

   @Override
   public boolean isSurfaceWorld() {
      return false;
   }

   @Override
   public float getCloudHeight() {
      return (float)8;
   }

   @Override
   public boolean canCoordinateBeSpawn(int par1, int par2) {
      return this.worldObj.getTopBlock(par1, par2).getMaterial().blocksMovement();
   }

   @Override
   public ChunkCoordinates getEntrancePortalLocation() {
      return new ChunkCoordinates(100, 50, 0);
   }

   @Override
   public int getAverageGroundLevel() {
      return 50;
   }

   @Override
   public boolean doesXZShowFog(int par1, int par2) {
      return true;
   }

   @Override
   public String getDimensionName() {
      return "The End";
   }
}
