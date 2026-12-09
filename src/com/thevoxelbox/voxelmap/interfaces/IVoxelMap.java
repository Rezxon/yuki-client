package com.thevoxelbox.voxelmap.interfaces;

import com.thevoxelbox.voxelmap.MapSettingsManager;
import com.thevoxelbox.voxelmap.RadarSettingsManager;

public interface IVoxelMap {
   IObservableChunkChangeNotifier getNotifier();

   MapSettingsManager getMapOptions();

   RadarSettingsManager getRadarOptions();

   IMap getMap();

   IRadar getRadar();

   IColorManager getColorManager();

   IWaypointManager getWaypointManager();

   IDimensionManager getDimensionManager();

   void setPermissions(boolean paramBoolean1, boolean paramBoolean2);

   void method_168(String var1);

   void method_167(String var1);
}
