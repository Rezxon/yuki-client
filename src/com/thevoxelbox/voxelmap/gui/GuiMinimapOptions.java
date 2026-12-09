package com.thevoxelbox.voxelmap.gui;

import com.thevoxelbox.voxelmap.MapSettingsManager;
import com.thevoxelbox.voxelmap.gui.overridden.EnumOptionsMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiOptionButtonMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiScreenMinimap;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiMinimapOptions extends GuiScreenMinimap {
   private IVoxelMap master;
   private static EnumOptionsMinimap[] relevantOptions;
   private final MapSettingsManager options;
   public String screenTitle = "Minimap Options";

   public GuiMinimapOptions(IVoxelMap master) {
      this.master = master;
      this.options = master.getMapOptions();
   }

   @Override
   public void s_() {
      relevantOptions = new EnumOptionsMinimap[]{
         EnumOptionsMinimap.COORDS,
         EnumOptionsMinimap.HIDE,
         EnumOptionsMinimap.LOCATION,
         EnumOptionsMinimap.SIZE,
         EnumOptionsMinimap.SQUARE,
         EnumOptionsMinimap.OLDNORTH,
         EnumOptionsMinimap.BEACONS,
         EnumOptionsMinimap.CAVEMODE
      };
      int var1 = 0;
      this.screenTitle = I18nUtils.getString("options.minimap.title");

      for (int var2 = 0; var2 < relevantOptions.length; var2++) {
         EnumOptionsMinimap var3 = relevantOptions[var2];
         GuiOptionButtonMinimap var4 = new GuiOptionButtonMinimap(
            var3.returnEnumOrdinal(), this.getWidth() / 2 - 155 + var1 % 2 * 160, this.getHeight() / 6 + 24 * (var1 >> 1), var3, this.options.getKeyText(var3)
         );
         this.getButtonList().add(var4);
         if (var3.equals(EnumOptionsMinimap.CAVEMODE)) {
            var4.enabled = this.options.cavesAllowed && this.master.getRadar() != null;
         }

         var1++;
      }

      GuiOptionButtonMinimap var5 = new GuiOptionButtonMinimap(
         101, this.getWidth() / 2 - 155, this.getHeight() / 6 + 120 - 6, 150, 20, I18nUtils.getString("options.minimap.radar")
      );
      var5.enabled = this.options.radarAllowed && this.master.getRadar() != null;
      this.getButtonList().add(var5);
      this.getButtonList()
         .add(new GuiButton(103, this.getWidth() / 2 + 5, this.getHeight() / 6 + 120 - 6, 150, 20, I18nUtils.getString("options.minimap.detailsperformance")));
      this.getButtonList().add(new GuiButton(102, this.getWidth() / 2 - 155, this.getHeight() / 6 + 144 - 6, 150, 20, I18nUtils.getString("options.controls")));
      this.getButtonList()
         .add(new GuiButton(100, this.getWidth() / 2 + 5, this.getHeight() / 6 + 144 - 6, 150, 20, I18nUtils.getString("options.minimap.waypoints")));
      this.getButtonList().add(new GuiButton(200, this.getWidth() / 2 - 100, this.getHeight() / 6 + 168, I18nUtils.getString("menu.returnToGame")));
   }

   @Override
   public void actionPerformed(GuiButton par1GuiButton) {
      if (par1GuiButton.enabled) {
         if (par1GuiButton.id < 100 && par1GuiButton instanceof GuiOptionButtonMinimap) {
            this.options.setOptionValue(((GuiOptionButtonMinimap)par1GuiButton).returnEnumOptions(), 1);
            par1GuiButton.displayString = this.options.getKeyText(EnumOptionsMinimap.getEnumOptions(par1GuiButton.id));
         }

         if (par1GuiButton.id == 103) {
            this.getMinecraft().displayGuiScreen(new GuiMinimapPerformance(this, this.master));
         }

         if (par1GuiButton.id == 102) {
            this.getMinecraft().displayGuiScreen(new GuiMinimapControls(this, this.master));
         }

         if (par1GuiButton.id == 101) {
            this.getMinecraft().displayGuiScreen(new GuiRadarOptions(this, this.master));
         }

         if (par1GuiButton.id == 100) {
            this.getMinecraft().displayGuiScreen(new GuiWaypoints(this, this.master));
         }

         if (par1GuiButton.id == 200) {
            this.getMinecraft().displayGuiScreen((GuiScreen)null);
         }
      }
   }

   @Override
   public void drawScreen(int par1, int par2, float par3) {
      super.drawMap();
      this.drawDefaultBackground();
      this.drawCenteredString(this.getFontRenderer(), this.screenTitle, this.getWidth() / 2, 20, 16777215);
      super.drawScreen(par1, par2, par3);
   }
}
