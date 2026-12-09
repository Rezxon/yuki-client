package com.thevoxelbox.voxelmap.gui;

import com.thevoxelbox.voxelmap.RadarSettingsManager;
import com.thevoxelbox.voxelmap.gui.overridden.GuiScreenMinimap;
import com.thevoxelbox.voxelmap.util.CustomMob;
import com.thevoxelbox.voxelmap.util.CustomMobsManager;
import com.thevoxelbox.voxelmap.util.EnumMobs;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiMobs extends GuiScreenMinimap {
   private final GuiScreen parentScreen;
   public final RadarSettingsManager options;
   public String screenTitle = "Select Mobs";
   private GuiSlotMobs mobsList;
   private GuiButton buttonDisable;
   private GuiButton buttonEnable;
   private String selectedMobName = null;
   public String tooltip = null;

   public GuiMobs(GuiScreen parentScreen, RadarSettingsManager options) {
      this.parentScreen = parentScreen;
      this.options = options;
   }

   @Override
   public void s_() {
      boolean var1 = false;
      this.screenTitle = I18nUtils.getString("options.minimap.mobs.title");
      this.mobsList = new GuiSlotMobs(this);
      this.mobsList.registerScrollButtons(7, 8);
      this.getButtonList()
         .add(
            this.buttonDisable = new GuiButton(
               -1, this.getWidth() / 2 - 154, this.getHeight() - 28, 100, 20, I18nUtils.getString("options.minimap.mobs.enable")
            )
         );
      this.getButtonList()
         .add(
            this.buttonEnable = new GuiButton(-2, this.getWidth() / 2 - 50, this.getHeight() - 28, 100, 20, I18nUtils.getString("options.minimap.mobs.disable"))
         );
      this.getButtonList().add(new GuiButton(65336, this.getWidth() / 2 + 4 + 50, this.getHeight() - 28, 100, 20, I18nUtils.getString("gui.done")));
      boolean var2 = this.tooltip != null;
      this.buttonDisable.enabled = var2;
      this.buttonEnable.enabled = var2;
   }

   @Override
   public void actionPerformed(GuiButton par1GuiButton) {
      if (par1GuiButton.enabled) {
         if (par1GuiButton.id == -1) {
            this.setMobEnabled(this.tooltip, true);
         }

         if (par1GuiButton.id == -2) {
            this.setMobEnabled(this.tooltip, false);
         }

         if (par1GuiButton.id == 65336) {
            this.getMinecraft().displayGuiScreen(this.parentScreen);
         }
      }
   }

   public void setSelectedMob(String mob) {
      this.tooltip = mob;
   }

   private boolean isMobEnabled(String selectedMobName2) {
      EnumMobs var2 = EnumMobs.getMobByName(this.tooltip);
      if (var2 != null) {
         return var2.enabled;
      } else {
         CustomMob var3 = CustomMobsManager.getCustomMobByName(this.tooltip);
         return var3 != null ? var3.enabled : false;
      }
   }

   private void setMobEnabled(String selectedMobName, boolean enabled) {
      for (EnumMobs var6 : EnumMobs.values()) {
         if (var6.name_2.equals(selectedMobName)) {
            var6.enabled = enabled;
         }
      }

      for (CustomMob var8 : CustomMobsManager.mobs) {
         if (var8.name.equals(selectedMobName)) {
            var8.enabled = enabled;
         }
      }
   }

   public void toggleMobVisibility() {
      EnumMobs var1 = EnumMobs.getMobByName(this.tooltip);
      if (var1 != null) {
         this.setMobEnabled(this.tooltip, !var1.enabled);
      } else {
         CustomMob var2 = CustomMobsManager.getCustomMobByName(this.tooltip);
         if (var2 != null) {
            this.setMobEnabled(this.tooltip, !var2.enabled);
         }
      }
   }

   @Override
   public void drawScreen(int par1, int par2, float par3) {
      super.drawMap();
      this.selectedMobName = null;
      this.mobsList.drawScreen(par1, par2, par3);
      this.drawCenteredString(this.getFontRenderer(), this.screenTitle, this.getWidth() / 2, 20, 16777215);
      boolean var4 = this.tooltip != null;
      this.buttonDisable.enabled = var4 && !this.isMobEnabled(this.tooltip);
      this.buttonEnable.enabled = var4 && this.isMobEnabled(this.tooltip);
      super.drawScreen(par1, par2, par3);
      if (this.selectedMobName != null) {
         this.drawTooltip(this.selectedMobName, par1, par2);
      }
   }

   public void drawTooltip(String par1Str, int par2, int par3) {
      if (par1Str != null) {
         int var4 = par2 + 12;
         int var5 = par3 - 12;
         int var6 = this.getFontRenderer().getStringWidth(par1Str);
         drawGradientRect((float)(var4 - 3), (float)(var5 - 3), (float)(var4 + var6 + 3), (float)(var5 + 8 + 3), -1073741824, -1073741824);
         this.getFontRenderer().drawStringWithShadow(par1Str, (float)var4, (float)var5, -1);
      }
   }

   public static String setTooltip(GuiMobs par0GuiWaypoints, String par1Str) {
      return par0GuiWaypoints.selectedMobName = par1Str;
   }
}
