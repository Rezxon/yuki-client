package com.thevoxelbox.voxelmap;

import com.thevoxelbox.voxelmap.interfaces.AbstractVoxelMap;
import com.thevoxelbox.voxelmap.interfaces.IColorManager;
import com.thevoxelbox.voxelmap.interfaces.IDimensionManager;
import com.thevoxelbox.voxelmap.interfaces.IMap;
import com.thevoxelbox.voxelmap.interfaces.IObservableChunkChangeNotifier;
import com.thevoxelbox.voxelmap.interfaces.IRadar;
import com.thevoxelbox.voxelmap.interfaces.IWaypointManager;
import com.thevoxelbox.voxelmap.util.DimensionManager;
import com.thevoxelbox.voxelmap.util.ObservableChunkChangeNotifier;
import net.minecraft.client.Minecraft;

public class VoxelMap extends AbstractVoxelMap {
   private MapSettingsManager mapOptions = null;
   private RadarSettingsManager radarOptions = null;
   private IMap map = null;
   private IRadar radar = null;
   private IColorManager colorManager = null;
   private IWaypointManager waypointManager = null;
   private IDimensionManager dimensionManager = null;
   private ObservableChunkChangeNotifier chunkChangeNotifier = new ObservableChunkChangeNotifier();

   public VoxelMap(boolean showUnderMenus, boolean isFair) {
      AbstractVoxelMap.instance = this;
      this.mapOptions = new MapSettingsManager();
      this.mapOptions.field_631 = showUnderMenus;
      this.radarOptions = new RadarSettingsManager();
      this.mapOptions.setRadarSettings(this.radarOptions);
      this.colorManager = new ColorManager(this);
      this.waypointManager = new WaypointManager(this);
      this.dimensionManager = new DimensionManager(this);
      this.map = new Map(this);
      this.mapOptions.loadAll();
   }

   public void onTickInGame(Minecraft mc) {
      this.map.onTickInGame(mc);
   }

   @Override
   public IObservableChunkChangeNotifier getNotifier() {
      return this.chunkChangeNotifier;
   }

   @Override
   public MapSettingsManager getMapOptions() {
      return this.mapOptions;
   }

   @Override
   public RadarSettingsManager getRadarOptions() {
      return this.radarOptions;
   }

   @Override
   public IMap getMap() {
      return this.map;
   }

   @Override
   public IRadar getRadar() {
      return this.radar;
   }

   @Override
   public IColorManager getColorManager() {
      return this.colorManager;
   }

   @Override
   public IWaypointManager getWaypointManager() {
      return this.waypointManager;
   }

   @Override
   public IDimensionManager getDimensionManager() {
      return this.dimensionManager;
   }

   @Override
   public void setPermissions(boolean hasRadarPermission, boolean hasCavemodePermission) {
      this.map.setPermissions(hasRadarPermission, hasCavemodePermission);
   }

   @Override
   public void method_168(String var1) {
      this.waypointManager.newSubWorldName(var1);
   }

   @Override
   public void method_167(String var1) {
      this.waypointManager.newSubWorldHash(var1);
   }
}
