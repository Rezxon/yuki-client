package com.thevoxelbox.voxelmap.gui;

import com.thevoxelbox.voxelmap.MapSettingsManager;
import com.thevoxelbox.voxelmap.gui.overridden.GuiOptionButtonMinimap;
import com.thevoxelbox.voxelmap.gui.overridden.GuiScreenMinimap;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;

public class GuiMinimapControls extends GuiScreenMinimap {
   private IVoxelMap master;
   private GuiScreen parentScreen;
   public String screenTitle = "Controls";
   private MapSettingsManager options;
   private int buttonId = -1;

   public GuiMinimapControls(GuiScreen par1GuiScreen, IVoxelMap master) {
      this.parentScreen = par1GuiScreen;
      this.options = master.getMapOptions();
   }

   private int getLeftBorder() {
      return this.getWidth() / 2 - 155;
   }

   @Override
   public void s_() {
      int var1 = this.getLeftBorder();

      for (int var2 = 0; var2 < this.options.keyBindings.length; var2++) {
         this.getButtonList()
            .add(
               new GuiOptionButtonMinimap(
                  var2, var1 + var2 % 2 * 160, this.getHeight() / 6 + 24 * (var2 >> 1), 70, 20, this.options.getOptionDisplayString(var2)
               )
            );
      }

      this.getButtonList().add(new GuiButton(200, this.getWidth() / 2 - 100, this.getHeight() / 6 + 168, I18nUtils.getString("gui.done")));
      this.screenTitle = I18nUtils.getString("controls.minimap.title");
   }

   @Override
   public void actionPerformed(GuiButton par1GuiButton) {
      for (int var2 = 0; var2 < this.options.keyBindings.length; var2++) {
         ((GuiButton)this.getButtonList().get(var2)).displayString = this.options.getOptionDisplayString(var2);
      }

      if (par1GuiButton.id == 200) {
         this.getMinecraft().displayGuiScreen(this.parentScreen);
      } else {
         this.buttonId = par1GuiButton.id;
         par1GuiButton.displayString = "> " + this.options.getOptionDisplayString(par1GuiButton.id) + " <";
      }
   }

   @Override
   public void mouseClicked(int par1, int par2, int par3) {
      if (this.buttonId >= 0) {
         this.buttonId = -1;
      } else {
         super.mouseClicked(par1, par2, par3);
      }
   }

   @Override
   public void keyTyped(char par1, int par2) {
      if (this.buttonId >= 0) {
         if (par2 != 1) {
            this.options.setKeyBinding(this.buttonId, par2);
         } else if (this.buttonId != 0) {
            this.options.setKeyBinding(this.buttonId, 0);
         }

         ((GuiButton)this.getButtonList().get(this.buttonId)).displayString = this.options.getOptionDisplayString(this.buttonId);
         this.buttonId = -1;
         KeyBinding.resetKeyBindingArrayAndHash();
      } else {
         super.keyTyped(par1, par2);
      }
   }

   @Override
   public void drawScreen(int par1, int par2, float par3) {
      super.drawMap();
      this.drawDefaultBackground();
      this.drawCenteredString(this.getFontRenderer(), this.screenTitle, this.getWidth() / 2, 20, 16777215);
      int var4 = this.getLeftBorder();

      label62:
      for (int var5 = 0; var5 < this.options.keyBindings.length; var5++) {
         boolean var6 = false;
         int var7 = 0;

         while (true) {
            while (var7 >= this.options.keyBindings.length) {
               if (var7 >= this.options.game.gameSettings.keyBindings.length
                  || this.options.keyBindings[var5].getKeyCode() != 0
                     && this.options.keyBindings[var5].getKeyCode() == this.options.game.gameSettings.keyBindings[var7].getKeyCode()
                     && !this.options.keyBindings[var5].equals(this.options.game.gameSettings.keyBindings[var7])) {
                  var6 = true;
                  if (this.buttonId == var5) {
                     ((GuiButton)this.getButtonList().get(var5)).displayString = "§f> §e??? §f<";
                  } else if (var6) {
                     ((GuiButton)this.getButtonList().get(var5)).displayString = "§c" + this.options.getOptionDisplayString(var5);
                  } else {
                     ((GuiButton)this.getButtonList().get(var5)).displayString = this.options.getOptionDisplayString(var5);
                  }

                  this.drawString(
                     this.getFontRenderer(),
                     this.options.getKeyBindingDescription(var5),
                     var4 + var5 % 2 * 160 + 70 + 6,
                     this.getHeight() / 6 + 24 * (var5 >> 1) + 7,
                     -1
                  );
                  continue label62;
               }

               var7++;
            }

            if (this.options.keyBindings[var5].getKeyCode() != 0
               && (
                  var7 != var5 && this.options.keyBindings[var5].getKeyCode() == this.options.keyBindings[var7].getKeyCode()
                     || this.options.keyBindings[var5].getKeyCode() == this.options.game.gameSettings.keyBindings[var7].getKeyCode()
                        && !this.options.keyBindings[var5].equals(this.options.game.gameSettings.keyBindings[var7])
               )) {
               var6 = true;
            } else {
               var7++;
            }
         }
      }

      this.drawCenteredString(
         this.getFontRenderer(), I18nUtils.getString("controls.minimap.unbind1"), this.getWidth() / 2, this.getHeight() / 6 + 115, 16777215
      );
      this.drawCenteredString(
         this.getFontRenderer(), I18nUtils.getString("controls.minimap.unbind2"), this.getWidth() / 2, this.getHeight() / 6 + 129, 16777215
      );
      super.drawScreen(par1, par2, par3);
   }
}
