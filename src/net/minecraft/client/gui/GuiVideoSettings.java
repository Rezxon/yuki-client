package net.minecraft.client.gui;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.src.GuiAnimationSettingsOF;
import net.minecraft.src.GuiDetailSettingsOF;
import net.minecraft.src.GuiOtherSettingsOF;
import net.minecraft.src.GuiPerformanceSettingsOF;
import net.minecraft.src.GuiQualitySettingsOF;

public class GuiVideoSettings extends GuiScreen {
   private GuiScreen parentGuiScreen;
   public String screenTitle = "Video Settings";
   private GameSettings guiGameSettings;
   private boolean is64bit;
   private static GameSettings.Options[] videoOptions = new GameSettings.Options[]{
      GameSettings.Options.options3,
      GameSettings.Options.RENDER_DISTANCE,
      GameSettings.Options.options4,
      GameSettings.Options.FRAMERATE_LIMIT,
      GameSettings.Options.AO_LEVEL,
      GameSettings.Options.options,
      GameSettings.Options.options5,
      GameSettings.Options.ADVANCED_OPENGL,
      GameSettings.Options.GAMMA,
      GameSettings.Options.options67,
      GameSettings.Options.options21,
      GameSettings.Options.options22,
      GameSettings.Options.options2
   };
   private int lastMouseX = 0;
   private int lastMouseY = 0;
   private long mouseStillTime = 0L;

   public GuiVideoSettings(GuiScreen par1GuiScreen, GameSettings par2GameSettings) {
      this.parentGuiScreen = par1GuiScreen;
      this.guiGameSettings = par2GameSettings;
   }

   @Override
   public void s_() {
      this.screenTitle = I18n.format("options.videoTitle");
      this.buttonList.clear();
      this.is64bit = false;
      String[] var1 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

      for (String var5 : var1) {
         String var6 = System.getProperty(var5);
         if (var6 != null && var6.contains("64")) {
            this.is64bit = true;
            break;
         }
      }

      boolean var13 = false;
      boolean var14 = !this.is64bit;
      GameSettings.Options[] var15 = videoOptions;
      int var7 = var15.length;
      boolean var8 = false;

      int var10;
      for (var10 = 0; var10 < var7; var10++) {
         GameSettings.Options var11 = var15[var10];
         if (var11 != null) {
            int var9 = this.width / 2 - 155 + var10 % 2 * 160;
            int var12 = this.height / 6 + 21 * (var10 / 2) - 10;
            if (var11.getEnumFloat()) {
               this.buttonList.add(new GuiOptionSlider(var11.returnEnumOrdinal(), var9, var12, var11));
            } else {
               this.buttonList.add(new GuiOptionButton(var11.returnEnumOrdinal(), var9, var12, var11, this.guiGameSettings.getKeyBinding(var11)));
            }
         }
      }

      int var21 = this.height / 6 + 21 * (var10 / 2) - 10;
      boolean var24 = false;
      int var16 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(202, var16, var21, "Quality..."));
      var21 += 21;
      var16 = this.width / 2 - 155 + 0;
      this.buttonList.add(new GuiOptionButton(201, var16, var21, "Details..."));
      var16 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(212, var16, var21, "Performance..."));
      var21 += 21;
      var16 = this.width / 2 - 155 + 0;
      this.buttonList.add(new GuiOptionButton(211, var16, var21, "Animations..."));
      var16 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(222, var16, var21, "Other..."));
      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168 + 11, I18n.format("gui.done")));
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button.id == GameSettings.Options.options67.ordinal()) {
            return;
         }

         int var2 = this.guiGameSettings.guiScale;
         if (button.id < 200 && button instanceof GuiOptionButton) {
            this.guiGameSettings.setOptionValue(((GuiOptionButton)button).returnEnumOptions(), 1);
            button.displayString = this.guiGameSettings.getKeyBinding(GameSettings.Options.getEnumOptions(button.id));
         }

         if (button.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentGuiScreen);
         }

         if (this.guiGameSettings.guiScale != var2) {
            ScaledResolution var3 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
            int var4 = var3.getScaledWidth();
            int var5 = var3.getScaledHeight();
            this.setWorldAndResolution(this.mc, var4, var5);
         }

         if (button.id == 201) {
            this.mc.gameSettings.saveOptions();
            GuiDetailSettingsOF var6 = new GuiDetailSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var6);
         }

         if (button.id == 202) {
            this.mc.gameSettings.saveOptions();
            GuiQualitySettingsOF var7 = new GuiQualitySettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var7);
         }

         if (button.id == 211) {
            this.mc.gameSettings.saveOptions();
            GuiAnimationSettingsOF var8 = new GuiAnimationSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var8);
         }

         if (button.id == 212) {
            this.mc.gameSettings.saveOptions();
            GuiPerformanceSettingsOF var9 = new GuiPerformanceSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var9);
         }

         if (button.id == 222) {
            this.mc.gameSettings.saveOptions();
            GuiOtherSettingsOF var10 = new GuiOtherSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var10);
         }

         if (button.id == GameSettings.Options.AO_LEVEL.ordinal()) {
            return;
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, this.is64bit ? 20 : 5, 16777215);
      String var4 = Config.getVersion();
      String var5 = "HD_U";
      if (var5.equals("HD")) {
         var4 = "OptiFine HD D6";
      }

      if (var5.equals("HD_U")) {
         var4 = "OptiFine HD D6 Ultra";
      }

      if (var5.equals("L")) {
         var4 = "OptiFine D6 Light";
      }

      this.drawString(this.fontRendererObj, var4, 2, this.height - 10, 8421504);
      String var6 = "Minecraft 1.7.10";
      int var7 = this.fontRendererObj.getStringWidth(var6);
      this.drawString(this.fontRendererObj, var6, this.width - var7 - 2, this.height - 10, 8421504);
      if (!this.is64bit && this.guiGameSettings.renderDistanceChunks > 8) {
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
      if (Math.abs(mouseX - this.lastMouseX) <= 5 && Math.abs(mouseY - this.lastMouseY) <= 5) {
         short var8 = 700;
         if (System.currentTimeMillis() >= this.mouseStillTime + (long)var8) {
            int var9 = this.width / 2 - 150;
            int var10 = this.height / 6 - 5;
            if (mouseY <= var10 + 98) {
               var10 += 105;
            }

            int var11 = var9 + 150 + 150;
            int var12 = var10 + 84 + 10;
            GuiButton var13 = this.getSelectedButton(mouseX, mouseY);
            if (var13 != null) {
               String var14 = this.getButtonName(var13.displayString);
               String[] var15 = this.getTooltipLines(var14);
               if (var15 == null) {
                  return;
               }

               Gui.drawRect((float)var9, (float)var10, (float)var11, (float)var12, -536870912);

               for (int var16 = 0; var16 < var15.length; var16++) {
                  String var17 = var15[var16];
                  this.fontRendererObj.drawStringWithShadow(var17, (float)(var9 + 5), (float)(var10 + 5 + var16 * 11), 14540253);
               }
            }
         }
      } else {
         this.lastMouseX = mouseX;
         this.lastMouseY = mouseY;
         this.mouseStillTime = System.currentTimeMillis();
      }
   }

   private String[] getTooltipLines(String btnName) {
      return btnName.equals("Graphics")
         ? new String[]{
            "Visual quality",
            "  Fast  - lower quality, faster",
            "  Fancy - higher quality, slower",
            "Changes the appearance of clouds, leaves, water,",
            "shadows and grass sides."
         }
         : (
            btnName.equals("Render Distance")
               ? new String[]{
                  "Visible distance",
                  "  2 Tiny - 32m (fastest)",
                  "  4 Short - 64m (faster)",
                  "  8 Normal - 128m",
                  "  16 Far - 256m (slower)",
                  "  32 Extreme - 512m (slowest!)",
                  "The Extreme view distance is very resource demanding!",
                  "Values over 16 Far are only effective in local worlds."
               }
               : (
                  btnName.equals("Smooth Lighting")
                     ? new String[]{
                        "Smooth lighting",
                        "  OFF - no smooth lighting (faster)",
                        "  Minimum - simple smooth lighting (slower)",
                        "  Maximum - complex smooth lighting (slowest)"
                     }
                     : (
                        btnName.equals("Smooth Lighting Level")
                           ? new String[]{
                              "Smooth lighting level",
                              "  OFF - no smooth lighting (faster)",
                              "  1% - light smooth lighting (slower)",
                              "  100% - dark smooth lighting (slower)"
                           }
                           : (
                              btnName.equals("Max Framerate")
                                 ? new String[]{
                                    "Max framerate",
                                    "  VSync - limit to monitor framerate (60, 30, 20)",
                                    "  5-255 - variable",
                                    "  Unlimited - no limit (fastest)",
                                    "The framerate limit decreases the FPS even if",
                                    "the limit value is not reached."
                                 }
                                 : (
                                    btnName.equals("View Bobbing")
                                       ? new String[]{"More realistic movement.", "When using mipmaps set it to OFF for best results."}
                                       : (
                                          btnName.equals("GUI Scale")
                                             ? new String[]{"GUI Scale", "Smaller GUI might be faster"}
                                             : (
                                                btnName.equals("Server Textures")
                                                   ? new String[]{"Server textures", "Use the resource pack recommended by the server"}
                                                   : (
                                                      btnName.equals("Advanced OpenGL")
                                                         ? new String[]{
                                                            "Detect and render only visible geometry",
                                                            "  OFF - all geometry is rendered (slower)",
                                                            "  Fast - only visible geometry is rendered (fastest)",
                                                            "  Fancy - conservative, avoids visual artifacts (faster)",
                                                            "The option is available only if it is supported by the ",
                                                            "graphic card."
                                                         }
                                                         : (
                                                            btnName.equals("Fog")
                                                               ? new String[]{
                                                                  "Fog type",
                                                                  "  Fast - faster fog",
                                                                  "  Fancy - slower fog, looks better",
                                                                  "  OFF - no fog, fastest",
                                                                  "The fancy fog is available only if it is supported by the ",
                                                                  "graphic card."
                                                               }
                                                               : (
                                                                  btnName.equals("Fog Start")
                                                                     ? new String[]{
                                                                        "Fog start",
                                                                        "  0.2 - the fog starts near the player",
                                                                        "  0.8 - the fog starts far from the player",
                                                                        "This option usually does not affect the performance."
                                                                     }
                                                                     : (
                                                                        btnName.equals("Brightness")
                                                                           ? new String[]{
                                                                              "Increases the brightness of darker objects",
                                                                              "  OFF - standard brightness",
                                                                              "  100% - maximum brightness for darker objects",
                                                                              "This options does not change the brightness of ",
                                                                              "fully black objects"
                                                                           }
                                                                           : (
                                                                              btnName.equals("Chunk Loading")
                                                                                 ? new String[]{
                                                                                    "Chunk Loading",
                                                                                    "  Default - unstable FPS when loading chunks",
                                                                                    "  Smooth - stable FPS",
                                                                                    "  Multi-Core - stable FPS, 3x faster world loading",
                                                                                    "Smooth and Multi-Core remove the stuttering and ",
                                                                                    "freezes caused by chunk loading.",
                                                                                    "Multi-Core can speed up 3x the world loading and",
                                                                                    "increase FPS by using a second CPU core."
                                                                                 }
                                                                                 : null
                                                                           )
                                                                     )
                                                               )
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   private String getButtonName(String displayString) {
      int var2 = displayString.indexOf(58);
      return var2 < 0 ? displayString : displayString.substring(0, var2);
   }

   private GuiButton getSelectedButton(int i, int j) {
      for (int var3 = 0; var3 < this.buttonList.size(); var3++) {
         GuiButton var4 = this.buttonList.get(var3);
         boolean var5 = i >= var4.xPosition && j >= var4.yPosition && i < var4.xPosition + var4.width && j < var4.yPosition + var4.height;
         if (var5) {
            return var4;
         }
      }

      return null;
   }

   public static int getButtonWidth(GuiButton btn) {
      return btn.width;
   }

   public static int getButtonHeight(GuiButton btn) {
      return btn.height;
   }
}
