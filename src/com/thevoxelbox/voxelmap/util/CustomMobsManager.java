package com.thevoxelbox.voxelmap.util;

import java.util.ArrayList;

public class CustomMobsManager {
   public static ArrayList<CustomMob> mobs = new ArrayList<>();

   public static void add(String name, boolean enabled) {
      CustomMob var2 = getCustomMobByName(name);
      if (var2 != null) {
         var2.enabled = enabled;
      } else {
         mobs.add(new CustomMob(name, enabled));
      }
   }

   public static void add(String name, boolean isHostile, boolean isNeutral) {
      CustomMob var3 = getCustomMobByName(name);
      if (var3 != null) {
         var3.isHostile = isHostile;
         var3.isNeutral = isNeutral;
      } else {
         mobs.add(new CustomMob(name, isHostile, isNeutral));
      }
   }

   public static CustomMob getCustomMobByName(String name) {
      for (CustomMob var2 : mobs) {
         if (var2.name.equals(name)) {
            return var2;
         }
      }

      return null;
   }
}
