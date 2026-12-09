package com.thevoxelbox.voxelmap.gui;

import com.thevoxelbox.voxelmap.MapSettingsManager;
import com.thevoxelbox.voxelmap.gui.overridden.EnumOptionsMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiOptionButtonMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiScreenMinimap;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiMinimapPerformance extends GuiScreenMinimap {
   private IVoxelMap master;
   private static final EnumOptionsMinimap[] relevantOptions = new EnumOptionsMinimap[]{
      EnumOptionsMinimap.LIGHTING,
      EnumOptionsMinimap.TERRAIN,
      EnumOptionsMinimap.WATERTRANSPARENCY,
      EnumOptionsMinimap.BLOCKTRANSPARENCY,
      EnumOptionsMinimap.BIOMES,
      EnumOptionsMinimap.FILTERING,
      EnumOptionsMinimap.CHUNKGRID,
      EnumOptionsMinimap.BIOMEOVERLAY
   };
   private GuiScreen parentScreen;
   public String screenTitle = "Details / Performance";
   private MapSettingsManager options;
   private int buttonId = -1;

   public GuiMinimapPerformance(GuiScreen par1GuiScreen, IVoxelMap master) {
      this.parentScreen = par1GuiScreen;
      this.options = master.getMapOptions();
   }

   private int getLeftBorder() {
      return this.getWidth() / 2 - 155;
   }

   @Override
   public void s_() {
      this.screenTitle = I18nUtils.getString("options.minimap.detailsperformance");
      int var1 = this.getLeftBorder();
      int var2 = 0;

      for (int var3 = 0; var3 < relevantOptions.length; var3++) {
         EnumOptionsMinimap var4 = relevantOptions[var3];
         String var5 = this.options.getKeyText(var4);
         if ((var4 == EnumOptionsMinimap.WATERTRANSPARENCY || var4 == EnumOptionsMinimap.BLOCKTRANSPARENCY || var4 == EnumOptionsMinimap.BIOMES)
            && !this.options.field_632
            && this.options.getOptionBooleanValue(var4)) {
            var5 = "§c" + var5;
         }

         GuiOptionButtonMinimap var6 = new GuiOptionButtonMinimap(
            var4.returnEnumOrdinal(), var1 + var2 % 2 * 160, this.getHeight() / 6 + 24 * (var2 >> 1), var4, var5
         );
         this.buttonList.add(var6);
         var2++;
      }

      this.buttonList.add(new GuiButton(200, this.getWidth() / 2 - 100, this.getHeight() / 6 + 168, I18nUtils.getString("gui.done")));
   }

   @Override
   public void actionPerformed(GuiButton par1GuiButton) {
      if (par1GuiButton.id < 100 && par1GuiButton instanceof GuiOptionButtonMinimap) {
         this.options.setOptionValue(((GuiOptionButtonMinimap)par1GuiButton).returnEnumOptions(), 1);
         String var2 = "";
         if ((
               par1GuiButton.id == EnumOptionsMinimap.WATERTRANSPARENCY.ordinal()
                  || par1GuiButton.id == EnumOptionsMinimap.BLOCKTRANSPARENCY.ordinal()
                  || par1GuiButton.id == EnumOptionsMinimap.BIOMES.ordinal()
            )
            && !this.options.field_632
            && this.options.getOptionBooleanValue(EnumOptionsMinimap.getEnumOptions(par1GuiButton.id))) {
            var2 = "§c";
         }

         par1GuiButton.displayString = var2 + this.options.getKeyText(EnumOptionsMinimap.getEnumOptions(par1GuiButton.id));
      }

      if (par1GuiButton.id == 200) {
         this.getMinecraft().displayGuiScreen(this.parentScreen);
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
