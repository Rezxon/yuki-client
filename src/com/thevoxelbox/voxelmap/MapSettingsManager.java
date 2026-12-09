package com.thevoxelbox.voxelmap;

import com.thevoxelbox.voxelmap.gui.overridden.EnumOptionsMinimap;
import com.thevoxelbox.voxelmap.util.ChatUtils;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

public class MapSettingsManager {
   public RadarSettingsManager radarOptions = null;
   private File settingsFile;
   public boolean field_631;
   private int SORT_DISTANCE = Runtime.getRuntime().availableProcessors();
   public boolean field_632 = this.SORT_DISTANCE > 0;
   public boolean field_633 = false;
   public boolean showUnderMenus = true;
   public boolean hide = true;
   public boolean waterTransparency = true;
   public boolean blockTransparency = this.field_632;
   public boolean squareMap = true;
   public boolean showBeacons = true;
   public boolean showWaypoints = this.field_632;
   public boolean field_634 = this.field_632;
   public boolean field_635 = this.field_632;
   public int zoom = 0;
   public boolean field_636 = false;
   public boolean field_637 = false;
   public boolean oldNorth = false;
   public boolean slopemap = true;
   public boolean dlSafe = true;
   public int sort = 0;
   public int maxWaypointDisplayDistance = -1;
   public boolean welcome = true;
   public int field_638 = 2;
   public int field_639 = 2;
   public int field_640 = 0;
   public int field_641 = 1;
   public Boolean radarAllowed = Boolean.TRUE;
   public Boolean cavesAllowed = Boolean.TRUE;
   public final int field_642 = 1;
   public final int field_643 = 2;
   public final int field_644 = 3;
   public final int field_645 = 4;
   public int biomeOverlay = 1;
   public boolean filtering = false;
   public boolean biomes = false;
   public KeyBinding keyBinding = new KeyBinding("key.minimap.zoom", 44, "controls.minimap.title", true);
   public KeyBinding keyBinding2 = new KeyBinding("key.minimap.togglefullscreen", 45, "controls.minimap.title", true);
   public KeyBinding keyBindMenu = new KeyBinding("key.minimap.voxelmapmenu", 50, "controls.minimap.title", true);
   public KeyBinding keyBindWaypointMenu = new KeyBinding("key.minimap.waypointmenu", 0, "controls.minimap.title", true);
   public KeyBinding keyBinding3 = new KeyBinding("key.minimap.waypointhotkey", 48, "controls.minimap.title", true);
   public KeyBinding keyBindMobToggle = new KeyBinding("key.minimap.togglemobs", 0, "controls.minimap.title", true);
   public KeyBinding[] keyBindings;
   public Minecraft game = null;
   private boolean multicore;
   public static MapSettingsManager instance;

   public MapSettingsManager() {
      instance = this;
      this.game = Minecraft.getMinecraft();
      this.keyBindings = new KeyBinding[]{this.keyBindMenu, this.keyBinding3, this.keyBinding, this.keyBinding2, this.keyBindMobToggle};
   }

   public void setRadarSettings(RadarSettingsManager radarSettings) {
      this.radarOptions = radarSettings;
   }

   public void loadAll() {
      this.settingsFile = new File(this.game.mcDataDir, "mods/VoxelMods/voxelmap.properties");

      try {
         if (this.settingsFile.exists()) {
            BufferedReader var1;
            String var2;
            for (var1 = new BufferedReader(new FileReader(this.settingsFile)); (var2 = var1.readLine()) != null; KeyBinding.resetKeyBindingArrayAndHash()) {
               String[] var3 = var2.split(":");
               if (var3[0].equals("Zoom Level")) {
                  this.field_638 = Integer.parseInt(var3[1]);
               } else if (var3[0].equals("Hide Minimap")) {
                  this.field_633 = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Show Coordinates")) {
                  this.showUnderMenus = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Enable Cave Mode")) {
                  this.hide = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Dynamic Lighting")) {
                  this.waterTransparency = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Height Map")) {
                  this.blockTransparency = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Slope Map")) {
                  this.squareMap = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Filtering")) {
                  this.showBeacons = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Water Transparency")) {
                  this.showWaypoints = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Block Transparency")) {
                  this.field_634 = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Biomes")) {
                  this.field_635 = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Biome Overlay")) {
                  this.zoom = Integer.parseInt(var3[1]);
               } else if (var3[0].equals("Chunk Grid")) {
                  this.field_636 = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Square Map")) {
                  this.field_637 = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Old North")) {
                  this.oldNorth = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Waypoint Beacons")) {
                  this.slopemap = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Waypoint Signs")) {
                  this.dlSafe = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Deathpoints")) {
                  this.sort = Integer.parseInt(var3[1]);
               } else if (var3[0].equals("Waypoint Max Distance")) {
                  this.maxWaypointDisplayDistance = Integer.parseInt(var3[1]);
               } else if (var3[0].equals("Waypoint Sort By")) {
                  this.biomeOverlay = Integer.parseInt(var3[1]);
               } else if (var3[0].equals("Welcome Message")) {
                  this.welcome = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("World Download Compatibility")) {
                  this.filtering = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Real Time Torch Flicker")) {
                  this.biomes = Boolean.parseBoolean(var3[1]);
               } else if (var3[0].equals("Map Corner")) {
                  this.field_641 = Integer.parseInt(var3[1]);
               } else if (var3[0].equals("Map Size")) {
                  this.field_640 = Integer.parseInt(var3[1]);
               } else if (var3[0].equals("Zoom Key")) {
                  this.keyBinding.setKeyCode(Keyboard.getKeyIndex(var3[1]));
               } else if (var3[0].equals("Fullscreen Key")) {
                  this.keyBinding2.setKeyCode(Keyboard.getKeyIndex(var3[1]));
               } else if (var3[0].equals("Menu Key")) {
                  this.keyBindMenu.setKeyCode(Keyboard.getKeyIndex(var3[1]));
               } else if (var3[0].equals("Waypoint Key")) {
                  this.keyBinding3.setKeyCode(Keyboard.getKeyIndex(var3[1]));
               } else if (var3[0].equals("Mob Key")) {
                  this.keyBindMobToggle.setKeyCode(Keyboard.getKeyIndex(var3[1]));
               }
            }

            if (this.radarOptions != null) {
               this.radarOptions.loadSettings(this.settingsFile);
            }

            var1.close();
         }

         this.saveAll();
      } catch (Exception var4) {
      }
   }

   public void saveAll() {
      File var1 = new File(this.game.mcDataDir, "/mods/VoxelMods/");
      if (!var1.exists()) {
         var1.mkdirs();
      }

      this.settingsFile = new File(var1, "voxelmap.properties");

      try {
         PrintWriter var2 = new PrintWriter(new FileWriter(this.settingsFile));
         var2.println("Zoom Level:" + Integer.toString(this.field_638));
         var2.println("Hide Minimap:" + Boolean.toString(this.field_633));
         var2.println("Show Coordinates:" + Boolean.toString(this.showUnderMenus));
         var2.println("Enable Cave Mode:" + Boolean.toString(this.hide));
         var2.println("Dynamic Lighting:" + Boolean.toString(this.waterTransparency));
         var2.println("Height Map:" + Boolean.toString(this.blockTransparency));
         var2.println("Slope Map:" + Boolean.toString(this.squareMap));
         var2.println("Filtering:" + Boolean.toString(this.showBeacons));
         var2.println("Water Transparency:" + Boolean.toString(this.showWaypoints));
         var2.println("Block Transparency:" + Boolean.toString(this.field_634));
         var2.println("Biomes:" + Boolean.toString(this.field_635));
         var2.println("Biome Overlay:" + Integer.toString(this.zoom));
         var2.println("Chunk Grid:" + Boolean.toString(this.field_636));
         var2.println("Square Map:" + Boolean.toString(this.field_637));
         var2.println("Old North:" + Boolean.toString(this.oldNorth));
         var2.println("Waypoint Beacons:" + Boolean.toString(this.slopemap));
         var2.println("Waypoint Signs:" + Boolean.toString(this.dlSafe));
         var2.println("Deathpoints:" + Integer.toString(this.sort));
         var2.println("Waypoint Max Distance:" + Integer.toString(this.maxWaypointDisplayDistance));
         var2.println("Waypoint Sort By:" + Integer.toString(this.biomeOverlay));
         var2.println("Welcome Message:" + Boolean.toString(this.welcome));
         var2.println("Map Corner:" + Integer.toString(this.field_641));
         var2.println("Map Size:" + Integer.toString(this.field_640));
         var2.println("Zoom Key:" + getKeyDisplayString(this.keyBinding.getKeyCode()));
         var2.println("Fullscreen Key:" + getKeyDisplayString(this.keyBinding2.getKeyCode()));
         var2.println("Menu Key:" + getKeyDisplayString(this.keyBindMenu.getKeyCode()));
         var2.println("Waypoint Key:" + getKeyDisplayString(this.keyBinding3.getKeyCode()));
         var2.println("Mob Key:" + getKeyDisplayString(this.keyBindMobToggle.getKeyCode()));
         if (this.radarOptions != null) {
            this.radarOptions.saveAll(var2);
         }

         var2.close();
      } catch (Exception var3) {
         ChatUtils.chatInfo(EnumChatFormatting.YELLOW + "Error Saving Settings " + var3.getLocalizedMessage());
      }
   }

   public String getKeyText(EnumOptionsMinimap par1EnumOptions) {
      String var2 = I18nUtils.getString(par1EnumOptions.getEnumString()) + ": ";
      if (par1EnumOptions.getEnumFloat()) {
         float var5 = this.getOptionFloatValue(par1EnumOptions);
         if (par1EnumOptions == EnumOptionsMinimap.ZOOM) {
            return var2 + (int)var5;
         } else if (par1EnumOptions == EnumOptionsMinimap.WAYPOINTDISTANCE) {
            return var5 < 0.0F ? var2 + I18nUtils.getString("options.minimap.waypoints.infinite") : var2 + (int)var5;
         } else {
            return var5 == 0.0F ? var2 + I18nUtils.getString("options.off") : var2 + (int)var5 + "%";
         }
      } else if (par1EnumOptions.getEnumBoolean()) {
         boolean var4 = this.getOptionBooleanValue(par1EnumOptions);
         return var4 ? var2 + I18nUtils.getString("options.on") : var2 + I18nUtils.getString("options.off");
      } else if (par1EnumOptions.getEnumList()) {
         String var3 = this.getOptionListValue(par1EnumOptions);
         return var2 + var3;
      } else {
         return var2;
      }
   }

   public float getOptionFloatValue(EnumOptionsMinimap par1EnumOptions) {
      if (par1EnumOptions == EnumOptionsMinimap.ZOOM) {
         return (float)this.field_638;
      } else {
         return par1EnumOptions == EnumOptionsMinimap.WAYPOINTDISTANCE ? (float)this.maxWaypointDisplayDistance : 0.0F;
      }
   }

   public boolean getOptionBooleanValue(EnumOptionsMinimap par1EnumOptions) {
      switch (par1EnumOptions) {
         case COORDS:
            return this.showUnderMenus;
         case HIDE:
            return this.field_633;
         case CAVEMODE:
            return this.cavesAllowed && this.hide;
         case LIGHTING:
            return this.waterTransparency;
         case SQUARE:
            return this.field_637;
         case OLDNORTH:
            return this.oldNorth;
         case WELCOME:
            return this.welcome;
         case FILTERING:
            return this.showBeacons;
         case WATERTRANSPARENCY:
            return this.showWaypoints;
         case BLOCKTRANSPARENCY:
            return this.field_634;
         case BIOMES:
            return this.field_635;
         case CHUNKGRID:
            return this.field_636;
         default:
            throw new IllegalArgumentException("Add code to handle EnumOptionMinimap: " + par1EnumOptions.getEnumString() + ". (possibly not a boolean)");
      }
   }

   public String getOptionListValue(EnumOptionsMinimap par1EnumOptions) {
      switch (par1EnumOptions) {
         case TERRAIN:
            if (this.squareMap && this.blockTransparency) {
               return I18nUtils.getString("options.minimap.terrain.both");
            } else if (this.blockTransparency) {
               return I18nUtils.getString("options.minimap.terrain.height");
            } else {
               if (this.squareMap) {
                  return I18nUtils.getString("options.minimap.terrain.slope");
               }

               return I18nUtils.getString("options.off");
            }
         case BEACONS:
            if (this.slopemap && this.dlSafe) {
               return I18nUtils.getString("options.minimap.ingamewaypoints.both");
            } else if (this.slopemap) {
               return I18nUtils.getString("options.minimap.ingamewaypoints.beacons");
            } else {
               if (this.dlSafe) {
                  return I18nUtils.getString("options.minimap.ingamewaypoints.signs");
               }

               return I18nUtils.getString("options.off");
            }
         case LOCATION:
            if (this.field_641 == 0) {
               return I18nUtils.getString("options.minimap.location.topleft");
            } else if (this.field_641 == 1) {
               return I18nUtils.getString("options.minimap.location.topright");
            } else if (this.field_641 == 2) {
               return I18nUtils.getString("options.minimap.location.bottomright");
            } else {
               if (this.field_641 == 3) {
                  return I18nUtils.getString("options.minimap.location.bottomleft");
               }

               return "Error";
            }
         case SIZE:
            if (this.field_640 == -1) {
               return I18nUtils.getString("options.minimap.size.small");
            } else if (this.field_640 == 0) {
               return I18nUtils.getString("options.minimap.size.medium");
            } else {
               if (this.field_640 == 1) {
                  return I18nUtils.getString("options.minimap.size.large");
               }

               return "error";
            }
         case BIOMEOVERLAY:
            if (this.zoom == 0) {
               return I18nUtils.getString("options.off");
            } else if (this.zoom == 1) {
               return I18nUtils.getString("options.minimap.biomeoverlay.solid");
            } else {
               if (this.zoom == 2) {
                  return I18nUtils.getString("options.minimap.biomeoverlay.transparent");
               }

               return "error";
            }
         case DEATHPOINTS:
            if (this.sort == 0) {
               return I18nUtils.getString("options.off");
            } else if (this.sort == 1) {
               return I18nUtils.getString("options.minimap.waypoints.deathpoints.mostrecent");
            } else {
               if (this.sort == 2) {
                  return I18nUtils.getString("options.minimap.waypoints.deathpoints.all");
               }

               return "error";
            }
         default:
            throw new IllegalArgumentException("Add code to handle EnumOptionMinimap: " + par1EnumOptions.getEnumString() + ". (possibly not a list value)");
      }
   }

   public void setOptionFloatValue(EnumOptionsMinimap par1EnumOptions, float par2) {
      if (par1EnumOptions == EnumOptionsMinimap.WAYPOINTDISTANCE) {
         float var3 = par2 * (float)9951 + (float)50;
         if (var3 > (float)10000) {
            var3 = (float)-1;
         }

         this.maxWaypointDisplayDistance = (int)var3;
      }
   }

   public void setOptionValue(EnumOptionsMinimap par1EnumOptions, int i) {
      switch (par1EnumOptions) {
         case COORDS:
            this.showUnderMenus = !this.showUnderMenus;
            break;
         case HIDE:
            this.field_633 = !this.field_633;
            break;
         case CAVEMODE:
            this.hide = !this.hide;
            break;
         case LIGHTING:
            this.waterTransparency = !this.waterTransparency;
            break;
         case SQUARE:
            this.field_637 = !this.field_637;
            break;
         case OLDNORTH:
            this.oldNorth = !this.oldNorth;
            break;
         case WELCOME:
            this.welcome = !this.welcome;
            break;
         case FILTERING:
            this.showBeacons = !this.showBeacons;
            break;
         case WATERTRANSPARENCY:
            this.showWaypoints = !this.showWaypoints;
            break;
         case BLOCKTRANSPARENCY:
            this.field_634 = !this.field_634;
            break;
         case BIOMES:
            this.field_635 = !this.field_635;
            break;
         case CHUNKGRID:
            this.field_636 = !this.field_636;
            break;
         case TERRAIN:
            if (this.squareMap && this.blockTransparency) {
               this.squareMap = false;
               this.blockTransparency = false;
            } else if (this.squareMap) {
               this.squareMap = false;
               this.blockTransparency = true;
            } else if (this.blockTransparency) {
               this.squareMap = true;
               this.blockTransparency = true;
            } else {
               this.squareMap = true;
               this.blockTransparency = false;
            }
            break;
         case BEACONS:
            if (this.slopemap && this.dlSafe) {
               this.slopemap = false;
               this.dlSafe = false;
            } else if (this.slopemap) {
               this.slopemap = false;
               this.dlSafe = true;
            } else if (this.dlSafe) {
               this.dlSafe = true;
               this.slopemap = true;
            } else {
               this.slopemap = true;
               this.dlSafe = false;
            }
            break;
         case LOCATION:
            this.field_641 = this.field_641 >= 3 ? 0 : this.field_641 + 1;
            break;
         case SIZE:
            this.field_640 = this.field_640 >= 1 ? -1 : this.field_640 + 1;
            break;
         case BIOMEOVERLAY:
            this.zoom++;
            if (this.zoom > 2) {
               this.zoom = 0;
            }
            break;
         case DEATHPOINTS:
            this.sort++;
            if (this.sort > 2) {
               this.sort = 0;
            }
            break;
         default:
            throw new IllegalArgumentException("Add code to handle EnumOptionMinimap: " + par1EnumOptions.getEnumString());
      }

      this.multicore = true;
   }

   public String getKeyBindingDescription(int par1) {
      return this.keyBindings[par1].getKeyDescription().equals("key.minimap.voxelmapmenu")
         ? I18nUtils.getString("key.minimap.menu")
         : I18nUtils.getString(this.keyBindings[par1].getKeyDescription());
   }

   public String getOptionDisplayString(int par1) {
      int var2 = this.keyBindings[par1].getKeyCode();
      return getKeyDisplayString(var2);
   }

   public static String getKeyDisplayString(int par0) {
      return par0 < 0 ? I18n.format("key.mouseButton", par0 + 101) : Keyboard.getKeyName(par0);
   }

   public void setKeyBinding(int par1, int par2) {
      this.keyBindings[par1].setKeyCode(par2);
      this.saveAll();
   }

   public void setSort(int sort) {
      if (sort != this.biomeOverlay && sort != -this.biomeOverlay) {
         this.biomeOverlay = sort;
      } else {
         this.biomeOverlay = -this.biomeOverlay;
      }
   }

   public boolean isChanged() {
      if (this.multicore) {
         this.multicore = false;
         return true;
      } else {
         return false;
      }
   }
}
