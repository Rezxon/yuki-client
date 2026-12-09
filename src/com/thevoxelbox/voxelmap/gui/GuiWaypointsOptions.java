package com.thevoxelbox.voxelmap.gui;

import com.thevoxelbox.voxelmap.MapSettingsManager;
import com.thevoxelbox.voxelmap.gui.overridden.EnumOptionsMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiOptionButtonMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiOptionSliderMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiScreenMinimap;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiWaypointsOptions extends GuiScreenMinimap {
   private static final EnumOptionsMinimap[] relevantOptions = new EnumOptionsMinimap[]{EnumOptionsMinimap.WAYPOINTDISTANCE, EnumOptionsMinimap.DEATHPOINTS};
   private final GuiScreen parent;
   private final MapSettingsManager options;
   public String screenTitle = "Radar Options";

   public GuiWaypointsOptions(GuiScreen parent, MapSettingsManager options) {
      this.parent = parent;
      this.options = options;
   }

   @Override
   public void s_() {
      int var1 = 0;
      this.screenTitle = I18nUtils.getString("options.minimap.waypoints.title");

      for (int var2 = 0; var2 < relevantOptions.length; var2++) {
         EnumOptionsMinimap var3 = relevantOptions[var2];
         if (var3.getEnumFloat()) {
            float var4 = this.options.getOptionFloatValue(var3);
            if (var4 < 0.0F) {
               var4 = (float)10001;
            }

            var4 = (var4 - (float)50) / (float)9951;
            this.getButtonList()
               .add(
                  new GuiOptionSliderMinimap(
                     var3.returnEnumOrdinal(), this.getWidth() / 2 - 155 + var1 % 2 * 160, this.getHeight() / 6 + 24 * (var1 >> 1), var3, var4, this.options
                  )
               );
         } else {
            GuiOptionButtonMinimap var6 = new GuiOptionButtonMinimap(
               var3.returnEnumOrdinal(),
               this.getWidth() / 2 - 155 + var1 % 2 * 160,
               this.getHeight() / 6 + 24 * (var1 >> 1),
               var3,
               this.options.getKeyText(var3)
            );
            this.getButtonList().add(var6);
         }

         var1++;
      }

      this.getButtonList().add(new GuiButton(200, this.getWidth() / 2 - 100, this.getHeight() / 6 + 168, I18nUtils.getString("gui.done")));
   }

   @Override
   public void actionPerformed(GuiButton par1GuiButton) {
      if (par1GuiButton.enabled) {
         if (par1GuiButton.id < 100 && par1GuiButton instanceof GuiOptionButtonMinimap) {
            this.options.setOptionValue(((GuiOptionButtonMinimap)par1GuiButton).returnEnumOptions(), 1);
            par1GuiButton.displayString = this.options.getKeyText(EnumOptionsMinimap.getEnumOptions(par1GuiButton.id));
         }

         if (par1GuiButton.id == 200) {
            this.getMinecraft().displayGuiScreen(this.parent);
         }
      }
   }

   @Override
   public void drawScreen(int par1, int par2, float par3) {
      super.drawMap();
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.getWidth() / 2, 20, 16777215);
      super.drawScreen(par1, par2, par3);
   }
}
