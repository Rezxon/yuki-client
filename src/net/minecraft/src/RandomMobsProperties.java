package net.minecraft.src;

import java.util.ArrayList;
import java.util.Properties;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

public class RandomMobsProperties {
   public String name = null;
   public String basePath = null;
   public ResourceLocation[] resourceLocations = null;
   public RandomMobsRule[] rules = null;

   public RandomMobsProperties(String path, ResourceLocation[] variants) {
      ConnectedParser var3 = new ConnectedParser("RandomMobs");
      this.name = var3.parseName(path);
      this.basePath = var3.parseBasePath(path);
      this.resourceLocations = variants;
   }

   public RandomMobsProperties(Properties props, String path, ResourceLocation baseResLoc) {
      ConnectedParser var4 = new ConnectedParser("RandomMobs");
      this.name = var4.parseName(path);
      this.basePath = var4.parseBasePath(path);
      this.rules = this.parseRules(props, baseResLoc, var4);
   }

   public ResourceLocation getTextureLocation(ResourceLocation loc, EntityLiving el) {
      if (this.rules != null) {
         for (int var3 = 0; var3 < this.rules.length; var3++) {
            RandomMobsRule var4 = this.rules[var3];
            if (var4.matches(el)) {
               return var4.getTextureLocation(loc, el.numTicksToChaseTarget_2);
            }
         }
      }

      if (this.resourceLocations != null) {
         int var5 = el.numTicksToChaseTarget_2;
         int var6 = var5 % this.resourceLocations.length;
         return this.resourceLocations[var6];
      } else {
         return loc;
      }
   }

   private RandomMobsRule[] parseRules(Properties props, ResourceLocation baseResLoc, ConnectedParser cp) {
      ArrayList var4 = new ArrayList();
      int var5 = props.size();

      for (int var6 = 0; var6 < var5; var6++) {
         int var7 = var6 + 1;
         String var8 = props.getProperty("skins." + var7);
         if (var8 != null) {
            int[] var9 = cp.parseIntList(var8);
            int[] var10 = cp.parseIntList(props.getProperty("weights." + var7));
            BiomeGenBase[] var11 = cp.parseBiomes(props.getProperty("biomes." + var7));
            RangeListInt var12 = cp.parseRangeListInt(props.getProperty("heights." + var7));
            if (var12 == null) {
               var12 = this.parseMinMaxHeight(props, var7);
            }

            RandomMobsRule var13 = new RandomMobsRule(baseResLoc, var9, var10, var11, var12);
            var4.add(var13);
         }
      }

      return (RandomMobsRule[])var4.toArray(new RandomMobsRule[var4.size()]);
   }

   private RangeListInt parseMinMaxHeight(Properties props, int index) {
      String var3 = props.getProperty("minHeight." + index);
      String var4 = props.getProperty("maxHeight." + index);
      if (var3 == null && var4 == null) {
         return null;
      } else {
         int var5 = 0;
         if (var3 != null) {
            var5 = Config.parseInt(var3, -1);
            if (var5 < 0) {
               Config.warn("Invalid minHeight: " + var3);
               return null;
            }
         }

         int var6 = 256;
         if (var4 != null) {
            var6 = Config.parseInt(var4, -1);
            if (var6 < 0) {
               Config.warn("Invalid maxHeight: " + var4);
               return null;
            }
         }

         if (var6 < 0) {
            Config.warn("Invalid minHeight, maxHeight: " + var3 + ", " + var4);
            return null;
         } else {
            RangeListInt var7 = new RangeListInt();
            var7.addRange(new RangeInt(var5, var6));
            return var7;
         }
      }
   }

   public boolean isValid(String path) {
      if (this.resourceLocations == null && this.rules == null) {
         Config.warn("No skins specified: " + path);
         return false;
      } else {
         if (this.rules != null) {
            for (int var2 = 0; var2 < this.rules.length; var2++) {
               RandomMobsRule var3 = this.rules[var2];
               if (!var3.isValid(path)) {
                  return false;
               }
            }
         }

         if (this.resourceLocations != null) {
            for (int var4 = 0; var4 < this.resourceLocations.length; var4++) {
               ResourceLocation var5 = this.resourceLocations[var4];
               if (!Config.hasResource(var5)) {
                  Config.warn("Texture not found: " + var5.getResourcePath());
                  return false;
               }
            }
         }

         return true;
      }
   }
}
