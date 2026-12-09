package net.minecraftforge.event.terraingen;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeEvent extends Event {
   public static class BiomeColor extends BiomeEvent {
      public int newColor;
   }

   public static class GetFoliageColor extends BiomeEvent {
      public GetFoliageColor() {
      }

      public GetFoliageColor(BiomeGenBase var1, int var2) {
      }
   }

   public static class GetGrassColor extends BiomeEvent {
      public GetGrassColor() {
      }

      public GetGrassColor(BiomeGenBase var1, int var2) {
      }
   }

   public static class GetWaterColor extends BiomeEvent {
      public GetWaterColor() {
      }

      public GetWaterColor(BiomeGenBase var1, int var2) {
      }
   }
}
