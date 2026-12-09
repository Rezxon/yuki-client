package net.minecraft.src;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

public class RandomMobsRule {
   private ResourceLocation baseResLoc = null;
   private int[] skins = null;
   private ResourceLocation[] resourceLocations = null;
   private int[] weights = null;
   private BiomeGenBase[] biomes = null;
   private RangeListInt heights = null;
   public int[] sumWeights = null;
   public int sumAllWeights = 1;

   public RandomMobsRule(ResourceLocation baseResLoc, int[] skins, int[] weights, BiomeGenBase[] biomes, RangeListInt heights) {
      this.baseResLoc = baseResLoc;
      this.skins = skins;
      this.weights = weights;
      this.biomes = biomes;
      this.heights = heights;
   }

   public boolean isValid(String path) {
      this.resourceLocations = new ResourceLocation[this.skins.length];
      ResourceLocation var2 = RandomMobs.getMcpatcherLocation(this.baseResLoc);
      if (var2 == null) {
         Config.warn("Invalid path: " + this.baseResLoc.getResourcePath());
         return false;
      } else {
         for (int var3 = 0; var3 < this.resourceLocations.length; var3++) {
            int var4 = this.skins[var3];
            if (var4 <= 1) {
               this.resourceLocations[var3] = this.baseResLoc;
            } else {
               ResourceLocation var5 = RandomMobs.getLocationIndexed(var2, var4);
               if (var5 == null) {
                  Config.warn("Invalid path: " + this.baseResLoc.getResourcePath());
                  return false;
               }

               if (!Config.hasResource(var5)) {
                  Config.warn("Texture not found: " + var5.getResourcePath());
                  return false;
               }

               this.resourceLocations[var3] = var5;
            }
         }

         if (this.weights != null) {
            if (this.weights.length > this.resourceLocations.length) {
               Config.warn("More weights defined than skins, trimming weights: " + path);
               int[] var10 = new int[this.resourceLocations.length];
               System.arraycopy(this.weights, 0, var10, 0, var10.length);
               this.weights = var10;
            }

            if (this.weights.length < this.resourceLocations.length) {
               Config.warn("Less weights defined than skins, expanding weights: " + path);
               int[] var11 = new int[this.resourceLocations.length];
               System.arraycopy(this.weights, 0, var11, 0, this.weights.length);
               int var8 = MathUtils.getAverage(this.weights);

               for (int var6 = this.weights.length; var6 < var11.length; var6++) {
                  var11[var6] = var8;
               }

               this.weights = var11;
            }

            this.sumWeights = new int[this.weights.length];
            int var7 = 0;

            for (int var9 = 0; var9 < this.weights.length; var9++) {
               if (this.weights[var9] < 0) {
                  Config.warn("Invalid weight: " + this.weights[var9]);
                  return false;
               }

               var7 += this.weights[var9];
               this.sumWeights[var9] = var7;
            }

            this.sumAllWeights = var7;
            if (this.sumAllWeights <= 0) {
               Config.warn("Invalid sum of all weights: " + var7);
               this.sumAllWeights = 1;
            }
         }

         return true;
      }
   }

   public boolean matches(EntityLiving el) {
      if (this.biomes != null) {
         BiomeGenBase var2 = el.spawnBiome;
         boolean var3 = false;

         for (int var4 = 0; var4 < this.biomes.length; var4++) {
            BiomeGenBase var5 = this.biomes[var4];
            if (var5 == var2) {
               var3 = true;
               break;
            }
         }

         if (!var3) {
            return false;
         }
      }

      return this.heights != null && el.spawnPosition != null ? this.heights.isInRange(el.spawnPosition.getY()) : true;
   }

   public ResourceLocation getTextureLocation(ResourceLocation loc, int randomId) {
      int var3 = 0;
      if (this.weights == null) {
         var3 = randomId % this.resourceLocations.length;
      } else {
         int var4 = randomId % this.sumAllWeights;

         for (int var5 = 0; var5 < this.sumWeights.length; var5++) {
            if (this.sumWeights[var5] > var4) {
               var3 = var5;
               break;
            }
         }
      }

      return this.resourceLocations[var3];
   }
}
