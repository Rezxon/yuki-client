package net.minecraft.src;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

public class GuiDetailSettingsOF extends GuiScreen {
   private GuiScreen prevScreen;
   public String title = "Detail Settings";
   private GameSettings settings;
   private static GameSettings.Options[] enumOptions = new GameSettings.Options[]{
      GameSettings.Options.options26,
      GameSettings.Options.CLOUD_HEIGHT,
      GameSettings.Options.options27,
      GameSettings.Options.options28,
      GameSettings.Options.options30,
      GameSettings.Options.options29,
      GameSettings.Options.options42,
      GameSettings.Options.options43,
      GameSettings.Options.options44,
      GameSettings.Options.SHOW_CAPES,
      GameSettings.Options.DEPTH_FOG,
      GameSettings.Options.options68,
      GameSettings.Options.options73,
      GameSettings.Options.options69,
      GameSettings.Options.options45,
      GameSettings.Options.options74
   };
   private int lastMouseX = 0;
   private int lastMouseY = 0;
   private long mouseStillTime = 0L;

   public GuiDetailSettingsOF(GuiScreen guiscreen, GameSettings gamesettings) {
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

         if (guibutton.id != GameSettings.Options.CLOUD_HEIGHT.ordinal()) {
            ScaledResolution var2 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
            int var3 = var2.getScaledWidth();
            int var4 = var2.getScaledHeight();
            this.setWorldAndResolution(this.mc, var3, var4);
         }
      }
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
      return btnName.equals("Clouds")
         ? new String[]{
            "Clouds",
            "  Default - as set by setting Graphics",
            "  Fast - lower quality, faster",
            "  Fancy - higher quality, slower",
            "  OFF - no clouds, fastest",
            "Fast clouds are rendered 2D.",
            "Fancy clouds are rendered 3D."
         }
         : (
            btnName.equals("Cloud Height")
               ? new String[]{"Cloud Height", "  OFF - default height", "  100% - above world height limit"}
               : (
                  btnName.equals("Trees")
                     ? new String[]{
                        "Trees",
                        "  Default - as set by setting Graphics",
                        "  Fast - lower quality, faster",
                        "  Fancy - higher quality, slower",
                        "Fast trees have opaque leaves.",
                        "Fancy trees have transparent leaves."
                     }
                     : (
                        btnName.equals("Grass")
                           ? new String[]{
                              "Grass",
                              "  Default - as set by setting Graphics",
                              "  Fast - lower quality, faster",
                              "  Fancy - higher quality, slower",
                              "Fast grass uses default side texture.",
                              "Fancy grass uses biome side texture."
                           }
                           : (
                              btnName.equals("Dropped Items")
                                 ? new String[]{
                                    "Dropped Items",
                                    "  Default - as set by setting Graphics",
                                    "  Fast - 2D dropped items, faster",
                                    "  Fancy - 3D dropped items, slower"
                                 }
                                 : (
                                    btnName.equals("Water")
                                       ? new String[]{
                                          "Water",
                                          "  Default - as set by setting Graphics",
                                          "  Fast  - lower quality, faster",
                                          "  Fancy - higher quality, slower",
                                          "Fast water (1 pass) has some visual artifacts",
                                          "Fancy water (2 pass) has no visual artifacts"
                                       }
                                       : (
                                          btnName.equals("Rain & Snow")
                                             ? new String[]{
                                                "Rain & Snow",
                                                "  Default - as set by setting Graphics",
                                                "  Fast  - light rain/snow, faster",
                                                "  Fancy - heavy rain/snow, slower",
                                                "  OFF - no rain/snow, fastest",
                                                "When rain is OFF the splashes and rain sounds",
                                                "are still active."
                                             }
                                             : (
                                                btnName.equals("Sky")
                                                   ? new String[]{
                                                      "Sky",
                                                      "  ON - sky is visible, slower",
                                                      "  OFF  - sky is not visible, faster",
                                                      "When sky is OFF the moon and sun are still visible."
                                                   }
                                                   : (
                                                      btnName.equals("Sun & Moon")
                                                         ? new String[]{
                                                            "Sun & Moon",
                                                            "  ON - sun and moon are visible (default)",
                                                            "  OFF  - sun and moon are not visible (faster)"
                                                         }
                                                         : (
                                                            btnName.equals("Stars")
                                                               ? new String[]{
                                                                  "Stars", "  ON - stars are visible, slower", "  OFF  - stars are not visible, faster"
                                                               }
                                                               : (
                                                                  btnName.equals("Depth Fog")
                                                                     ? new String[]{
                                                                        "Depth Fog",
                                                                        "  ON - fog moves closer at bedrock levels (default)",
                                                                        "  OFF - same fog at all levels"
                                                                     }
                                                                     : (
                                                                        btnName.equals("Show Capes")
                                                                           ? new String[]{
                                                                              "Show Capes",
                                                                              "  ON - show player capes (default)",
                                                                              "  OFF - do not show player capes"
                                                                           }
                                                                           : (
                                                                              btnName.equals("Held Item Tooltips")
                                                                                 ? new String[]{
                                                                                    "Held item tooltips",
                                                                                    "  ON - show tooltips for held items (default)",
                                                                                    "  OFF - do not show tooltips for held items"
                                                                                 }
                                                                                 : (
                                                                                    btnName.equals("Translucent Blocks")
                                                                                       ? new String[]{
                                                                                          "Translucent Blocks",
                                                                                          "  Fancy - correct color blending (default)",
                                                                                          "  Fast - fast color blending (faster)",
                                                                                          "Controls the color blending of translucent blocks",
                                                                                          "with different color (stained glass, water, ice)",
                                                                                          "when placed behind each other with air between them."
                                                                                       }
                                                                                       : (
                                                                                          btnName.equals("Dynamic FOV")
                                                                                             ? new String[]{
                                                                                                "Dynamic FOV",
                                                                                                "  ON - enable dynamic FOV (default)",
                                                                                                "  OFF - disable dynamic FOV",
                                                                                                "Changes the field of view (FOV) when flying, sprinting",
                                                                                                "or pulling a bow."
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
