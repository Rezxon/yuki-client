package net.minecraftforge.common;

import net.minecraft.world.biome.BiomeGenBase;

public class BiomeDictionary {
   public static BiomeDictionary.Type[] getTypesForBiome(BiomeGenBase var0) {
      return null;
   }

   public static boolean isBiomeRegistered(BiomeGenBase var0) {
      return false;
   }

   public static enum Type {
      END,
      FOREST,
      JUNGLE,
      MESA,
      MOUNTAIN,
      MUSHROOM,
      NETHER,
      OCEAN,
      PLAINS,
      RIVER,
      SANDY,
      SAVANNA,
      SWAMP;
   }
}
