package net.minecraft.src;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

public class GuiOtherSettingsOF extends GuiScreen implements GuiYesNoCallback {
   private GuiScreen prevScreen;
   public String title = "Other Settings";
   private GameSettings settings;
   private static GameSettings.Options[] enumOptions = new GameSettings.Options[]{
      GameSettings.Options.options35,
      GameSettings.Options.options54,
      GameSettings.Options.WEATHER,
      GameSettings.Options.TIME,
      GameSettings.Options.USE_FULLSCREEN,
      GameSettings.Options.options56,
      GameSettings.Options.options36,
      GameSettings.Options.options37
   };
   private int lastMouseX = 0;
   private int lastMouseY = 0;
   private long mouseStillTime = 0L;

   public GuiOtherSettingsOF(GuiScreen guiscreen, GameSettings gamesettings) {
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

      this.buttonList.add(new GuiButton(210, this.width / 2 - 100, this.height / 6 + 168 + 11 - 44, "Reset Video Settings..."));
      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168 + 11, I18n.format("gui.done")));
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
            this.mc.gameSettings.saveOptions();
            GuiYesNo var2 = new GuiYesNo(this, "Reset all video settings to their default values?", "", 9999);
            this.mc.displayGuiScreen(var2);
         }

         if (guibutton.id != GameSettings.Options.CLOUD_HEIGHT.ordinal()) {
            ScaledResolution var5 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
            int var3 = var5.getScaledWidth();
            int var4 = var5.getScaledHeight();
            this.setWorldAndResolution(this.mc, var3, var4);
         }
      }
   }

   @Override
   public void confirmClicked(boolean flag, int i) {
      if (flag) {
         this.mc.gameSettings.resetSettings();
      }

      this.mc.displayGuiScreen(this);
   }

   @Override
   public void drawScreen(int x, int y, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 20, 16777215);
      super.drawScreen(x, y, f);
      if (Math.abs(x - this.lastMouseX) <= 5 && Math.abs(y - this.lastMouseY) <= 5) {
         short var4 = 700;
         if (System.currentTimeMillis() >= this.mouseStillTime + (long)var4) {
            int var5 = this.width / 2 - 150;
            int var6 = this.height / 6 - 5;
            if (y <= var6 + 98) {
               var6 += 105;
            }

            int var7 = var5 + 150 + 150;
            int var8 = var6 + 84 + 10;
            GuiButton var9 = this.getSelectedButton(x, y);
            if (var9 != null) {
               String var10 = this.getButtonName(var9.displayString);
               String[] var11 = this.getTooltipLines(var10);
               if (var11 == null) {
                  return;
               }

               Gui.drawRect((float)var5, (float)var6, (float)var7, (float)var8, -536870912);

               for (int var12 = 0; var12 < var11.length; var12++) {
                  String var13 = var11[var12];
                  this.fontRendererObj.drawStringWithShadow(var13, (float)(var5 + 5), (float)(var6 + 5 + var12 * 11), 14540253);
               }
            }
         }
      } else {
         this.lastMouseX = x;
         this.lastMouseY = y;
         this.mouseStillTime = System.currentTimeMillis();
      }
   }

   private String[] getTooltipLines(String btnName) {
      return btnName.equals("Autosave")
         ? new String[]{"Autosave interval", "Default autosave interval (2s) is NOT RECOMMENDED.", "Autosave causes the famous Lag Spike of Death."}
         : (
            btnName.equals("Lagometer")
               ? new String[]{
                  "Lagometer",
                  " OFF - no lagometer, faster",
                  " ON - debug screen with lagometer, slower",
                  "Shows the lagometer on the debug screen (F3).",
                  "* White - tick",
                  "* Red - chunk loading",
                  "* Green - frame rendering + internal server",
                  "* Blue - internal server (when Smooth World is ON)"
               }
               : (
                  btnName.equals("Debug Profiler")
                     ? new String[]{
                        "Debug Profiler",
                        "  ON - debug profiler is active, slower",
                        "  OFF - debug profiler is not active, faster",
                        "The debug profiler collects and shows debug information",
                        "when the debug screen is open (F3)"
                     }
                     : (
                        btnName.equals("Time")
                           ? new String[]{
                              "Time",
                              " Default - normal day/night cycles",
                              " Day Only - day only",
                              " Night Only - night only",
                              "The time setting is only effective in CREATIVE mode",
                              "and for local worlds."
                           }
                           : (
                              btnName.equals("Weather")
                                 ? new String[]{
                                    "Weather",
                                    "  ON - weather is active, slower",
                                    "  OFF - weather is not active, faster",
                                    "The weather controls rain, snow and thunderstorms.",
                                    "Weather control is only possible for local worlds."
                                 }
                                 : (
                                    btnName.equals("Fullscreen")
                                       ? new String[]{
                                          "Fullscreen",
                                          "  ON - use fullscreen mode",
                                          "  OFF - use window mode",
                                          "Fullscreen mode may be faster or slower than",
                                          "window mode, depending on the graphics card."
                                       }
                                       : (
                                          btnName.equals("Fullscreen Mode")
                                             ? new String[]{
                                                "Fullscreen mode",
                                                "  Default - use desktop screen resolution, slower",
                                                "  WxH - use custom screen resolution, may be faster",
                                                "The selected resolution is used in fullscreen mode (F11).",
                                                "Lower resolutions should generally be faster."
                                             }
                                             : (btnName.equals("3D Anaglyph") ? new String[]{"3D mode used with red-cyan 3D glasses."} : null)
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
         int var5 = GuiVideoSettings.getButtonWidth(var4);
         int var6 = GuiVideoSettings.getButtonHeight(var4);
         boolean var7 = i >= var4.xPosition && j >= var4.yPosition && i < var4.xPosition + var5 && j < var4.yPosition + var6;
         if (var7) {
            return var4;
         }
      }

      return null;
   }
}
