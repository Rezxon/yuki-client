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

public class GuiPerformanceSettingsOF extends GuiScreen {
   private GuiScreen prevScreen;
   public String title = "Performance Settings";
   private GameSettings settings;
   private static GameSettings.Options[] enumOptions = new GameSettings.Options[]{
      GameSettings.Options.options25,
      GameSettings.Options.options48,
      GameSettings.Options.options23,
      GameSettings.Options.options24,
      GameSettings.Options.options46,
      GameSettings.Options.options47,
      GameSettings.Options.options71,
      GameSettings.Options.options70,
      GameSettings.Options.options72
   };
   private int lastMouseX = 0;
   private int lastMouseY = 0;
   private long mouseStillTime = 0L;

   public GuiPerformanceSettingsOF(GuiScreen guiscreen, GameSettings gamesettings) {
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
      return btnName.equals("Smooth FPS")
         ? new String[]{
            "Stabilizes FPS by flushing the graphic driver buffers",
            "  OFF - no stabilization, FPS may fluctuate",
            "  ON - FPS stabilization",
            "This option is graphics driver dependant and its effect",
            "is not always visible"
         }
         : (
            btnName.equals("Smooth World")
               ? new String[]{
                  "Removes lag spikes caused by the internal server.",
                  "  OFF - no stabilization, FPS may fluctuate",
                  "  ON - FPS stabilization",
                  "Stabilizes FPS by distributing the internal server load.",
                  "Effective only for local worlds and single-core CPU."
               }
               : (
                  btnName.equals("Load Far")
                     ? new String[]{
                        "Loads the world chunks at distance Far.",
                        "Switching the render distance does not cause all chunks ",
                        "to be loaded again.",
                        "  OFF - world chunks loaded up to render distance",
                        "  ON - world chunks loaded at distance Far, allows",
                        "       fast render distance switching"
                     }
                     : (
                        btnName.equals("Preloaded Chunks")
                           ? new String[]{
                              "Defines an area in which no chunks will be loaded",
                              "  OFF - after 5m new chunks will be loaded",
                              "  2 - after 32m  new chunks will be loaded",
                              "  8 - after 128m new chunks will be loaded",
                              "Higher values need more time to load all the chunks",
                              "and may decrease the FPS."
                           }
                           : (
                              btnName.equals("Chunk Updates")
                                 ? new String[]{
                                    "Chunk updates",
                                    " 1 - (default) slower world loading, higher FPS",
                                    " 3 - faster world loading, lower FPS",
                                    " 5 - fastest world loading, lowest FPS",
                                    "Number of chunk updates per rendered frame,",
                                    "higher values may destabilize the framerate."
                                 }
                                 : (
                                    btnName.equals("Dynamic Updates")
                                       ? new String[]{
                                          "Dynamic chunk updates",
                                          " OFF - (default) standard chunk updates per frame",
                                          " ON - more updates while the player is standing still",
                                          "Dynamic updates force more chunk updates while",
                                          "the player is standing still to load the world faster."
                                       }
                                       : (
                                          btnName.equals("Lazy Chunk Loading")
                                             ? new String[]{
                                                "Lazy Chunk Loading",
                                                " OFF - default server chunk loading",
                                                " ON - lazy server chunk loading (smoother)",
                                                "Smooths the integrated server chunk loading by",
                                                "distributing the chunks over several ticks.",
                                                "Turn it OFF if parts of the world do not load correctly.",
                                                "Effective only for local worlds and single-core CPU."
                                             }
                                             : (
                                                btnName.equals("Fast Math")
                                                   ? new String[]{
                                                      "Fast Math",
                                                      " OFF - standard math (default)",
                                                      " ON - faster math",
                                                      "Uses optimized sin() and cos() functions which can",
                                                      "better utilize the CPU cache and increase the FPS."
                                                   }
                                                   : (
                                                      btnName.equals("Fast Render")
                                                         ? new String[]{
                                                            "Fast Render",
                                                            " OFF - standard rendering (default)",
                                                            " ON - faster rendering",
                                                            "Uses optimized rendering algorithm which decreases",
                                                            "the GPU load and may substantionally increase the FPS.",
                                                            "Not compatible with shaders and some other mods!"
                                                         }
                                                         : null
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
