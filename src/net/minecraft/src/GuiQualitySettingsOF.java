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

public class GuiQualitySettingsOF extends GuiScreen {
   private GuiScreen prevScreen;
   public String title = "Quality Settings";
   private GameSettings settings;
   private static GameSettings.Options[] enumOptions = new GameSettings.Options[]{
      GameSettings.Options.MIPMAP_LEVELS,
      GameSettings.Options.MIPMAP_TYPE,
      GameSettings.Options.ANISOTROPIC_FILTERING,
      GameSettings.Options.options65,
      GameSettings.Options.CLEAR_WATER,
      GameSettings.Options.options60,
      GameSettings.Options.BETTER_GRASS,
      GameSettings.Options.BETTER_SNOW,
      GameSettings.Options.options62,
      GameSettings.Options.options63,
      GameSettings.Options.options59,
      GameSettings.Options.options61,
      GameSettings.Options.options64,
      GameSettings.Options.options66,
      GameSettings.Options.CUSTOM_SKY,
      GameSettings.Options.DYNAMIC_LIGHTS
   };
   private int lastMouseX = 0;
   private int lastMouseY = 0;
   private long mouseStillTime = 0L;

   public GuiQualitySettingsOF(GuiScreen guiscreen, GameSettings gamesettings) {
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
                  int var14 = 14540253;
                  if (var13.endsWith("!")) {
                     var14 = 16719904;
                  }

                  this.fontRendererObj.drawStringWithShadow(var13, (float)(var5 + 5), (float)(var6 + 5 + var12 * 11), var14);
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
      return btnName.equals("Mipmap Levels")
         ? new String[]{
            "Visual effect which makes distant objects look better",
            "by smoothing the texture details",
            "  OFF - no smoothing",
            "  1 - minimum smoothing",
            "  4 - maximum smoothing",
            "This option usually does not affect the performance."
         }
         : (
            btnName.equals("Mipmap Type")
               ? new String[]{
                  "Visual effect which makes distant objects look better",
                  "by smoothing the texture details",
                  "  Nearest - rough smoothing",
                  "  Linear - fine smoothing",
                  "This option usually does not affect the performance."
               }
               : (
                  btnName.equals("Anisotropic Filtering")
                     ? new String[]{
                        "Anisotropic Filtering",
                        " OFF - (default) standard texture detail (faster)",
                        " 2-16 - finer details in mipmapped textures (slower)",
                        "The Anisotropic Filtering restores details in mipmapped",
                        "textures. Higher values may decrease the FPS."
                     }
                     : (
                        btnName.equals("Antialiasing")
                           ? new String[]{
                              "Antialiasing",
                              " OFF - (default) no antialiasing (faster)",
                              " 2-16 - antialiased lines and edges (slower)",
                              "The Antialiasing smooths jagged lines and ",
                              "sharp color transitions.",
                              "Higher values may substantially decrease the FPS.",
                              "Not all levels are supported by all graphics cards.",
                              "Effective after a RESTART!"
                           }
                           : (
                              btnName.equals("Clear Water")
                                 ? new String[]{"Clear Water", "  ON - clear, transparent water", "  OFF - default water"}
                                 : (
                                    btnName.equals("Better Grass")
                                       ? new String[]{
                                          "Better Grass",
                                          "  OFF - default side grass texture, fastest",
                                          "  Fast - full side grass texture, slower",
                                          "  Fancy - dynamic side grass texture, slowest"
                                       }
                                       : (
                                          btnName.equals("Better Snow")
                                             ? new String[]{
                                                "Better Snow",
                                                "  OFF - default snow, faster",
                                                "  ON - better snow, slower",
                                                "Shows snow under transparent blocks (fence, tall grass)",
                                                "when bordering with snow blocks"
                                             }
                                             : (
                                                btnName.equals("Random Mobs")
                                                   ? new String[]{
                                                      "Random Mobs",
                                                      "  OFF - no random mobs, faster",
                                                      "  ON - random mobs, slower",
                                                      "Random mobs uses random textures for the game creatures.",
                                                      "It needs a texture pack which has multiple mob textures."
                                                   }
                                                   : (
                                                      btnName.equals("Swamp Colors")
                                                         ? new String[]{
                                                            "Swamp Colors",
                                                            "  ON - use swamp colors (default), slower",
                                                            "  OFF - do not use swamp colors, faster",
                                                            "The swamp colors affect grass, leaves, vines and water."
                                                         }
                                                         : (
                                                            btnName.equals("Smooth Biomes")
                                                               ? new String[]{
                                                                  "Smooth Biomes",
                                                                  "  ON - smoothing of biome borders (default), slower",
                                                                  "  OFF - no smoothing of biome borders, faster",
                                                                  "The smoothing of biome borders is done by sampling and",
                                                                  "averaging the color of all surrounding blocks.",
                                                                  "Affected are grass, leaves, vines and water."
                                                               }
                                                               : (
                                                                  btnName.equals("Custom Fonts")
                                                                     ? new String[]{
                                                                        "Custom Fonts",
                                                                        "  ON - uses custom fonts (default), slower",
                                                                        "  OFF - uses default font, faster",
                                                                        "The custom fonts are supplied by the current",
                                                                        "texture pack"
                                                                     }
                                                                     : (
                                                                        btnName.equals("Custom Colors")
                                                                           ? new String[]{
                                                                              "Custom Colors",
                                                                              "  ON - uses custom colors (default), slower",
                                                                              "  OFF - uses default colors, faster",
                                                                              "The custom colors are supplied by the current",
                                                                              "texture pack"
                                                                           }
                                                                           : (
                                                                              btnName.equals("Show Capes")
                                                                                 ? new String[]{
                                                                                    "Show Capes",
                                                                                    "  ON - show player capes (default)",
                                                                                    "  OFF - do not show player capes"
                                                                                 }
                                                                                 : (
                                                                                    btnName.equals("Connected Textures")
                                                                                       ? new String[]{
                                                                                          "Connected Textures",
                                                                                          "  OFF - no connected textures (default)",
                                                                                          "  Fast - fast connected textures",
                                                                                          "  Fancy - fancy connected textures",
                                                                                          "Connected textures joins the textures of glass,",
                                                                                          "sandstone and bookshelves when placed next to",
                                                                                          "each other. The connected textures are supplied",
                                                                                          "by the current texture pack."
                                                                                       }
                                                                                       : (
                                                                                          btnName.equals("Far View")
                                                                                             ? new String[]{
                                                                                                "Far View",
                                                                                                " OFF - (default) standard view distance",
                                                                                                " ON - 3x view distance",
                                                                                                "Far View is very resource demanding!",
                                                                                                "3x view distance => 9x chunks to be loaded => FPS / 9",
                                                                                                "Standard view distances: 32, 64, 128, 256",
                                                                                                "Far view distances: 96, 192, 384, 512"
                                                                                             }
                                                                                             : (
                                                                                                btnName.equals("Natural Textures")
                                                                                                   ? new String[]{
                                                                                                      "Natural Textures",
                                                                                                      "  OFF - no natural textures (default)",
                                                                                                      "  ON - use natural textures",
                                                                                                      "Natural textures remove the gridlike pattern",
                                                                                                      "created by repeating blocks of the same type.",
                                                                                                      "It uses rotated and flipped variants of the base",
                                                                                                      "block texture. The configuration for the natural",
                                                                                                      "textures is supplied by the current texture pack"
                                                                                                   }
                                                                                                   : (
                                                                                                      btnName.equals("Custom Sky")
                                                                                                         ? new String[]{
                                                                                                            "Custom Sky",
                                                                                                            "  ON - custom sky textures (default), slow",
                                                                                                            "  OFF - default sky, faster",
                                                                                                            "The custom sky textures are supplied by the current",
                                                                                                            "texture pack"
                                                                                                         }
                                                                                                         : (
                                                                                                            btnName.equals("Dynamic Lights")
                                                                                                               ? new String[]{
                                                                                                                  "Dynamic Lights",
                                                                                                                  "  OFF - no dynamic lights (default)",
                                                                                                                  "  Fast - fast dynamic lights (updated every 500ms)",
                                                                                                                  "  Fancy - fancy dynamic lights (updated in real-time)",
                                                                                                                  "Enables light emitting items (torch, glowstone, etc.)",
                                                                                                                  "to illuminate everything around them when held in hand,",
                                                                                                                  "equipped by other player or dropped on the ground"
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
