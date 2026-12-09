package com.thevoxelbox.voxelmap.gui;

import com.thevoxelbox.voxelmap.RadarSettingsManager;
import com.thevoxelbox.voxelmap.gui.overridden.EnumOptionsMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiOptionButtonMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiScreenMinimap;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiRadarOptions extends GuiScreenMinimap {
   private IVoxelMap master;
   private static final EnumOptionsMinimap[] relevantOptions = new EnumOptionsMinimap[]{
      EnumOptionsMinimap.SHOWRADAR,
      EnumOptionsMinimap.RANDOMOBS,
      EnumOptionsMinimap.SHOWHOSTILES,
      EnumOptionsMinimap.SHOWNEUTRALS,
      EnumOptionsMinimap.SHOWPLAYERS,
      EnumOptionsMinimap.SHOWPLAYERNAMES,
      EnumOptionsMinimap.SHOWPLAYERHELMETS,
      EnumOptionsMinimap.SHOWMOBHELMETS,
      EnumOptionsMinimap.RADARFILTERING,
      EnumOptionsMinimap.RADAROUTLINES
   };
   private final GuiScreen parent;
   private final RadarSettingsManager options;
   public String screenTitle = "Radar Options";

   public GuiRadarOptions(GuiScreen parent, IVoxelMap master) {
      this.parent = parent;
      this.options = master.getRadarOptions();
   }

   @Override
   public void s_() {
      int var1 = 0;
      this.screenTitle = I18nUtils.getString("options.minimap.radar.title");

      for (int var2 = 0; var2 < relevantOptions.length; var2++) {
         EnumOptionsMinimap var3 = relevantOptions[var2];
         GuiOptionButtonMinimap var4 = new GuiOptionButtonMinimap(
            var3.returnEnumOrdinal(), this.getWidth() / 2 - 155 + var1 % 2 * 160, this.getHeight() / 6 + 24 * (var1 >> 1), var3, this.options.getKeyText(var3)
         );
         this.getButtonList().add(var4);
         var1++;
      }

      for (Object var6 : this.getButtonList()) {
         if (var6 instanceof GuiOptionButtonMinimap) {
            GuiOptionButtonMinimap var7 = (GuiOptionButtonMinimap)var6;
            if (!var7.returnEnumOptions().equals(EnumOptionsMinimap.SHOWRADAR)) {
               var7.enabled = this.options.showHostiles;
            }

            if (var7.returnEnumOptions().equals(EnumOptionsMinimap.SHOWPLAYERHELMETS) || var7.returnEnumOptions().equals(EnumOptionsMinimap.SHOWPLAYERNAMES)) {
               var7.enabled = var7.enabled && this.options.showNeutrals;
            } else if (var7.returnEnumOptions().equals(EnumOptionsMinimap.SHOWMOBHELMETS)) {
               var7.enabled = var7.enabled && (this.options.showPlayerNames || this.options.showPlayers);
            }
         }
      }

      this.getButtonList()
         .add(new GuiButton(101, this.getWidth() / 2 - 155, this.getHeight() / 6 + 144 - 6, 150, 20, I18nUtils.getString("options.minimap.radar.selectmobs")));
      this.getButtonList().add(new GuiButton(200, this.getWidth() / 2 - 100, this.getHeight() / 6 + 168, I18nUtils.getString("gui.done")));
   }

   @Override
   public void actionPerformed(GuiButton par1GuiButton) {
      if (par1GuiButton.enabled) {
         if (par1GuiButton.id < 100 && par1GuiButton instanceof GuiOptionButtonMinimap) {
            this.options.setOptionValue(((GuiOptionButtonMinimap)par1GuiButton).returnEnumOptions(), 1);
            par1GuiButton.displayString = this.options.getKeyText(EnumOptionsMinimap.getEnumOptions(par1GuiButton.id));

            for (Object var3 : this.getButtonList()) {
               if (var3 instanceof GuiOptionButtonMinimap) {
                  GuiOptionButtonMinimap var4 = (GuiOptionButtonMinimap)var3;
                  if (!var4.returnEnumOptions().equals(EnumOptionsMinimap.SHOWRADAR)) {
                     var4.enabled = this.options.showHostiles;
                  }

                  if (var4.returnEnumOptions() == EnumOptionsMinimap.SHOWPLAYERHELMETS || var4.returnEnumOptions() == EnumOptionsMinimap.SHOWPLAYERNAMES) {
                     var4.enabled = var4.enabled && this.options.showNeutrals;
                  } else if (var4.returnEnumOptions().equals(EnumOptionsMinimap.SHOWMOBHELMETS)) {
                     var4.enabled = var4.enabled && (this.options.showPlayerNames || this.options.showPlayers);
                  }
               } else if (var3 instanceof GuiButton) {
                  GuiButton var5 = (GuiButton)var3;
                  if (var5.id == 101) {
                     var5.enabled = this.options.showHostiles;
                  }
               }
            }
         }

         if (par1GuiButton.id == 101) {
            this.getMinecraft().displayGuiScreen(new GuiMobs(this, this.options));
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
      this.drawCenteredString(this.getFontRenderer(), this.screenTitle, this.getWidth() / 2, 20, 16777215);
      super.drawScreen(par1, par2, par3);
   }
}
