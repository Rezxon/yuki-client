package com.thevoxelbox.voxelmap;

import com.thevoxelbox.voxelmap.gui.overridden.EnumOptionsMinimap;
import com.thevoxelbox.voxelmap.util.CustomMob;
import com.thevoxelbox.voxelmap.util.CustomMobsManager;
import com.thevoxelbox.voxelmap.util.EnumMobs;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.PrintWriter;
import net.minecraft.client.Minecraft;

public class RadarSettingsManager {
   public Minecraft game;
   private boolean show;
   public boolean showHostiles = true;
   public boolean showPlayers = true;
   public boolean showNeutrals = true;
   public boolean showPlayerNames = false;
   public boolean outlines = true;
   public boolean filtering = true;
   public boolean showHelmetsPlayers = true;
   public boolean showHelmetsMobs = true;
   public boolean randomobs = true;
   public boolean somethingChanged = true;
   public float fontScale = 1.0F;

   public RadarSettingsManager() {
      this.game = Minecraft.getMinecraft();
   }

   public void loadSettings(File settingsFile) {
      try {
         BufferedReader var2 = new BufferedReader(new FileReader(settingsFile));

         String var3;
         while ((var3 = var2.readLine()) != null) {
            String[] var4 = var3.split(":");
            if (var4[0].equals("Show Radar")) {
               this.showHostiles = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Show Hostiles")) {
               this.showPlayers = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Show Players")) {
               this.showNeutrals = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Show Neutrals")) {
               this.showPlayerNames = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Filter Mob Icons")) {
               this.showHelmetsPlayers = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Outline Mob Icons")) {
               this.filtering = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Show Player Helmets")) {
               this.showHelmetsMobs = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Show Mob Helmets")) {
               this.randomobs = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Show Player Names")) {
               this.outlines = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Font Scale")) {
               this.fontScale = Float.parseFloat(var4[1]);
            } else if (var4[0].equals("Randomobs")) {
               this.somethingChanged = Boolean.parseBoolean(var4[1]);
            } else if (var4[0].equals("Hidden Mobs")) {
               this.applyHiddenMobSettings(var4[1]);
            }
         }

         var2.close();
      } catch (Exception var5) {
      }
   }

   private void applyHiddenMobSettings(String hiddenMobs) {
      String[] var2 = hiddenMobs.split(",");

      for (int var3 = 0; var3 < var2.length; var3++) {
         EnumMobs var4 = EnumMobs.getMobByName(var2[var3]);
         if (var4 != null) {
            var4.enabled = false;
         } else {
            CustomMobsManager.add(var2[var3], false);
         }
      }
   }

   public void saveAll(PrintWriter out) {
      out.println("Show Radar:" + Boolean.toString(this.showHostiles));
      out.println("Show Hostiles:" + Boolean.toString(this.showPlayers));
      out.println("Show Players:" + Boolean.toString(this.showNeutrals));
      out.println("Show Neutrals:" + Boolean.toString(this.showPlayerNames));
      out.println("Filter Mob Icons:" + Boolean.toString(this.showHelmetsPlayers));
      out.println("Outline Mob Icons:" + Boolean.toString(this.filtering));
      out.println("Show Player Helmets:" + Boolean.toString(this.showHelmetsMobs));
      out.println("Show Mob Helmets:" + Boolean.toString(this.randomobs));
      out.println("Show Player Names:" + Boolean.toString(this.outlines));
      out.println("Font Scale:" + Float.toString(this.fontScale));
      out.println("Randomobs:" + Boolean.toString(this.somethingChanged));
      out.print("Hidden Mobs:");

      for (EnumMobs var5 : EnumMobs.values()) {
         if (var5.isTopLevelUnit && !var5.enabled) {
            out.print(var5.name_2 + ",");
         }
      }

      for (CustomMob var7 : CustomMobsManager.mobs) {
         if (!var7.enabled) {
            out.print(var7.name + ",");
         }
      }

      out.println();
   }

   public String getKeyText(EnumOptionsMinimap par1EnumOptions) {
      String var2 = I18nUtils.getString(par1EnumOptions.getEnumString()) + ": ";
      if (par1EnumOptions.getEnumBoolean()) {
         boolean var3 = this.getOptionBooleanValue(par1EnumOptions);
         return var3 ? var2 + I18nUtils.getString("options.on") : var2 + I18nUtils.getString("options.off");
      } else {
         return var2;
      }
   }

   public boolean getOptionBooleanValue(EnumOptionsMinimap par1EnumOptions) {
      switch (par1EnumOptions) {
         case SHOWRADAR:
            return this.showHostiles;
         case SHOWHOSTILES:
            return this.showPlayers;
         case SHOWPLAYERS:
            return this.showNeutrals;
         case SHOWNEUTRALS:
            return this.showPlayerNames;
         case SHOWPLAYERHELMETS:
            return this.showHelmetsMobs;
         case SHOWMOBHELMETS:
            return this.randomobs;
         case SHOWPLAYERNAMES:
            return this.outlines;
         case RADAROUTLINES:
            return this.filtering;
         case RADARFILTERING:
            return this.showHelmetsPlayers;
         case RANDOMOBS:
            return this.somethingChanged;
         default:
            throw new IllegalArgumentException("Add code to handle EnumOptionMinimap: " + par1EnumOptions.getEnumString() + ". (possibly not a boolean)");
      }
   }

   public void setOptionValue(EnumOptionsMinimap par1EnumOptions, int i) {
      switch (par1EnumOptions) {
         case SHOWRADAR:
            this.showHostiles = !this.showHostiles;
            break;
         case SHOWHOSTILES:
            this.showPlayers = !this.showPlayers;
            break;
         case SHOWPLAYERS:
            this.showNeutrals = !this.showNeutrals;
            break;
         case SHOWNEUTRALS:
            this.showPlayerNames = !this.showPlayerNames;
            break;
         case SHOWPLAYERHELMETS:
            this.showHelmetsMobs = !this.showHelmetsMobs;
            break;
         case SHOWMOBHELMETS:
            this.randomobs = !this.randomobs;
            break;
         case SHOWPLAYERNAMES:
            this.outlines = !this.outlines;
            break;
         case RADAROUTLINES:
            this.filtering = !this.filtering;
            break;
         case RADARFILTERING:
            this.showHelmetsPlayers = !this.showHelmetsPlayers;
            break;
         case RANDOMOBS:
            this.somethingChanged = !this.somethingChanged;
            break;
         default:
            throw new IllegalArgumentException("Add code to handle EnumOptionMinimap: " + par1EnumOptions.getEnumString());
      }

      this.show = true;
   }

   public boolean isChanged() {
      if (this.show) {
         this.show = false;
         return true;
      } else {
         return false;
      }
   }
}
