package net.minecraft.src;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

public class GuiAnimationSettingsOF extends GuiScreen {
   private GuiScreen prevScreen;
   public String title = "Animation Settings";
   private GameSettings settings;
   private static GameSettings.Options[] enumOptions = new GameSettings.Options[]{
      GameSettings.Options.options31,
      GameSettings.Options.options32,
      GameSettings.Options.options33,
      GameSettings.Options.options34,
      GameSettings.Options.options38,
      GameSettings.Options.options39,
      GameSettings.Options.options40,
      GameSettings.Options.options41,
      GameSettings.Options.options49,
      GameSettings.Options.options50,
      GameSettings.Options.options51,
      GameSettings.Options.options52,
      GameSettings.Options.options53,
      GameSettings.Options.options55,
      GameSettings.Options.options57,
      GameSettings.Options.options58,
      GameSettings.Options.ANIMATED_TEXTURES,
      GameSettings.Options.PARTICLES
   };

   public GuiAnimationSettingsOF(GuiScreen guiscreen, GameSettings gamesettings) {
      this.prevScreen = guiscreen;
      this.settings = gamesettings;
   }

   @Override
   public void s_() {
      int var1 = 0;

      for (GameSettings.Options var5 : enumOptions) {
         int var6 = this.width / 2 - 155 + var1 % 2 * 160;
         int var7 = this.height / 6 + 21 * (var1 / 2) - 10;
         if (!var5.getEnumFloat()) {
            this.buttonList.add(new GuiOptionButton(var5.returnEnumOrdinal(), var6, var7, var5, this.settings.getKeyBinding(var5)));
         } else {
            this.buttonList.add(new GuiOptionSlider(var5.returnEnumOrdinal(), var6, var7, var5));
         }

         var1++;
      }

      this.buttonList.add(new GuiButton(210, this.width / 2 - 155, this.height / 6 + 168 + 11, 70, 20, "All ON"));
      this.buttonList.add(new GuiButton(211, this.width / 2 - 155 + 80, this.height / 6 + 168 + 11, 70, 20, "All OFF"));
      this.buttonList.add(new GuiOptionButton(200, this.width / 2 + 5, this.height / 6 + 168 + 11, I18n.format("gui.done")));
   }

   @Override
   public void actionPerformed(GuiButton guibutton) {
      if (guibutton.enabled) {
         if (guibutton.id < 200 && guibutton instanceof GuiOptionButton) {
            this.settings.setOptionValue(((GuiOptionButton)guibutton).returnEnumOptions(), 1);
            guibutton.displayString = this.settings.getKeyBinding(GameSettings.Options.getEnumOptions(guibutton.id));
         }

         if (guibutton.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.prevScreen);
         }

         if (guibutton.id == 210) {
            this.mc.gameSettings.setAllAnimations(true);
         }

         if (guibutton.id == 211) {
            this.mc.gameSettings.setAllAnimations(false);
         }

         if (guibutton.id != GameSettings.Options.CLOUD_HEIGHT.ordinal()) {
            ScaledResolution var2 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
            int var3 = var2.getScaledWidth();
            int var4 = var2.getScaledHeight();
            this.setWorldAndResolution(this.mc, var3, var4);
         }
      }
   }

   @Override
   public void drawScreen(int i, int j, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 20, 16777215);
      super.drawScreen(i, j, f);
   }
}
