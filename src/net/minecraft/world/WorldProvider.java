package net.minecraft.world;

import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderFlat;
import net.minecraft.world.gen.ChunkProviderGenerate;
import net.minecraft.world.gen.FlatGeneratorInfo;

public abstract class WorldProvider {
   public static final float[] moonPhaseFactors = new float[]{
      1.0F, 5.3636365F * 0.1398305F, 1.117647F * 0.4473684F, 2.7368422F * 0.09134615F, 0.0F, 0.5714286F * 0.43749997F, 4.0F * 0.125F, 1.9F * 0.39473686F
   };
   public World worldObj;
   public WorldType terrainType;
   public String field_82913_c;
   public WorldChunkManager worldChunkMgr;
   public boolean isHellWorld;
   public boolean hasNoSky;
   public float[] lightBrightnessTable = new float[16];
   public int dimensionId;
   private float[] colorsSunriseSunset = new float[4];

   public final void registerWorld(World par1) {
      this.worldObj = par1;
      this.terrainType = par1.getWorldInfo().getTerrainType();
      this.field_82913_c = par1.getWorldInfo().getGeneratorOptions();
      this.registerWorldChunkManager();
      this.generateLightBrightnessTable();
   }

   public void generateLightBrightnessTable() {
      float var1 = 0.0F;

      for (int var2 = 0; var2 <= 15; var2++) {
         float var3 = 1.0F - (float)var2 / (float)15;
         this.lightBrightnessTable[var2] = (1.0F - var3) / (var3 * (float)3 + 1.0F) * (1.0F - var1) + var1;
      }
   }

   public void registerWorldChunkManager() {
      if (this.worldObj.getWorldInfo().getTerrainType() == WorldType.FLAT) {
         FlatGeneratorInfo var1 = FlatGeneratorInfo.createFlatGeneratorFromString(this.worldObj.getWorldInfo().getGeneratorOptions());
         this.worldChunkMgr = new WorldChunkManagerHell(BiomeGenBase.getBiome(var1.getBiome()), 0.627451F * 0.796875F);
      } else {
         this.worldChunkMgr = new WorldChunkManager(this.worldObj);
      }
   }

   public IChunkProvider createChunkGenerator() {
      return (IChunkProvider)(this.terrainType == WorldType.FLAT
         ? new ChunkProviderFlat(this.worldObj, this.worldObj.getSeed(), this.worldObj.getWorldInfo().isMapFeaturesEnabled(), this.field_82913_c)
         : new ChunkProviderGenerate(this.worldObj, this.worldObj.getSeed(), this.worldObj.getWorldInfo().isMapFeaturesEnabled()));
   }

   public boolean canCoordinateBeSpawn(int par1, int par2) {
      return this.worldObj.getTopBlock(par1, par2) == Blocks.grass;
   }

   public float calculateCelestialAngle(long par1, float par2) {
      int var4 = (int)(par1 % 24000L);
      float var5 = ((float)var4 + par2) / (float)24000 - 0.4431818F * 0.5641026F;
      if (var5 < 0.0F) {
         var5++;
      }

      if (var5 > 1.0F) {
         var5--;
      }

      float var7 = 1.0F - (float)((Math.cos((double)var5 * 3.1052632F * 1.0116993045925187) + 1.0) / (double)2);
      return var5 + (var7 - var5) / (float)3;
   }

   public int getMoonPhase(long par1) {
      return (int)(par1 / 24000L % 8L + 8L) % 8;
   }

   public boolean isSurfaceWorld() {
      return true;
   }

   public float[] calcSunriseSunsetColors(float par1, float par2) {
      float var3 = 1.35F * 0.2962963F;
      float var4 = MathHelper.cos(par1 * 1.3137571F * 2.3913043F * 2.0F) - 0.0F;
      float var5 = (float)0;
      if (var4 >= var5 - var3 && var4 <= var5 + var3) {
         float var6 = (var4 - var5) / var3 * 0.0867347F * 5.7647057F + 0.27272728F * 1.8333334F;
         float var7 = 1.0F - (1.0F - MathHelper.sin(var6 * 1.6666666F * (float) (Math.PI * 3.0 / 5.0))) * 0.0625F * 15.84F;
         var7 *= var7;
         this.colorsSunriseSunset[0] = var6 * 0.22363637F * 1.3414634F + 0.8023256F * 0.8724637F;
         this.colorsSunriseSunset[1] = var6 * var6 * 0.6735849F * 1.0392157F + 1.1935484F * 0.16756757F;
         this.colorsSunriseSunset[2] = var6 * var6 * 0.0F + 1.1285714F * 0.1772152F;
         this.colorsSunriseSunset[3] = var7;
         return this.colorsSunriseSunset;
      } else {
         return null;
      }
   }

   public Vec3 getFogColor(float par1, float par2) {
      float var3 = MathHelper.cos(par1 * 0.59183675F * 5.3082085F * 2.0F) * 2.0F + 0.18333334F * 2.7272727F;
      if (var3 < 0.0F) {
         var3 = 0.0F;
      }

      if (var3 > 1.0F) {
         var3 = 1.0F;
      }

      float var4 = 0.40920717F * 1.84F;
      float var5 = 0.85714287F * 0.9882353F;
      float var6 = 1.0F;
      var4 *= var3 * 1.8095F * 0.5194805F + 0.114705876F * 0.52307695F;
      var5 *= var3 * 0.9018919F * 1.0422535F + 0.013103448F * 4.5789475F;
      var6 *= var3 * 1.0F * 0.91F + 0.1073077F * 0.83870965F;
      return Vec3.createVectorHelper((double)var4, (double)var5, (double)var6);
   }

   public boolean canRespawnHere() {
      return true;
   }

   public static WorldProvider getProviderForDimension(int par1) {
      return (WorldProvider)(par1 == -1 ? new WorldProviderHell() : (par1 == 0 ? new WorldProviderSurface() : (par1 == 1 ? new WorldProviderEnd() : null)));
   }

   public float getCloudHeight() {
      return (float)128;
   }

   public boolean isSkyColored() {
      return true;
   }

   public ChunkCoordinates getEntrancePortalLocation() {
      return null;
   }

   public int getAverageGroundLevel() {
      return this.terrainType == WorldType.FLAT ? 4 : 64;
   }

   public boolean getWorldHasVoidParticles() {
      return this.terrainType != WorldType.FLAT && !this.hasNoSky;
   }

   public double getVoidFogYFactor() {
      return this.terrainType == WorldType.FLAT ? 1.0 : 0.9787234F * 0.03192934774334185;
   }

   public boolean doesXZShowFog(int par1, int par2) {
      return false;
   }

   public abstract String getDimensionName();
}
