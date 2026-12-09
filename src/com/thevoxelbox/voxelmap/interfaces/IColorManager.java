package com.thevoxelbox.voxelmap.interfaces;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Set;

public interface IColorManager {
   int COLOR_FAILED_LOAD = -65025;

   BufferedImage getColorPicker();

   BufferedImage getBlockImage(int paramInt1, int paramInt2);

   boolean checkForChanges();

   int colorAdder(int var1, int var2);

   int colorMultiplier(int var1, int var2);

   int getBlockColorWithDefaultTint(int var1, int var2, int var3);

   int getBlockColor(int var1, int var2, int var3);

   void setSkyColor(int paramInt);

   int getMapImageInt();

   Set<Integer> getBiomeTintsAvailable();

   boolean isOptifineInstalled();

   HashMap<String, Integer[]> getBlockTintTables();

   int getAirColor();
}
