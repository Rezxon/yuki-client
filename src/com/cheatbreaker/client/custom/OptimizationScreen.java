package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.element.module.ModuleListElement;
import com.cheatbreaker.client.ui.element.module.ModulesGuiButtonElement;
import com.cheatbreaker.client.ui.element.type.LabelElement;
import com.cheatbreaker.client.ui.element.type.ToggleElement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

public class OptimizationScreen extends ModuleListElement {
   public static final String TITLE = "Optimization Settings";
   private static final int ACCENT = -12418828;
   private final OptimizationMenuButton menuButton;
   private final List<AbstractModulesGuiElement> optRows = new ArrayList<>();
   private final ModulesGuiButtonElement hiddenApply;
   private List savedRows;
   private ModulesGuiButtonElement savedApply;
   private boolean optActive;

   public OptimizationScreen(List var1, float var2, int var3, int var4, int var5, int var6) {
      super(var1, var2, var3, var4, var5, var6);
      this.menuButton = new OptimizationMenuButton(this, -12418828, var2);
      this.hiddenApply = new HiddenButton(this.cb.playBold18px, var2);
      this.optRows.add(new LabelElement(OptimizationSettings.headerSetting("CPU SETS"), var2));
      this.optRows.add(new ToggleElement(OptimizationSettings.cpuSetSetting(), var2));
      this.optRows.add(new LabelElement(OptimizationSettings.headerSetting("GPU"), var2));
      this.optRows.add(new ToggleElement(OptimizationSettings.gpuPrioritySetting(), var2));
      this.optRows.add(new LabelElement(OptimizationSettings.headerSetting("WINDOWS PRIORITY"), var2));
      this.optRows.add(new ToggleElement(OptimizationSettings.winPrioritySetting(), var2));
      HudCache.addRows(this.optRows, var2);
   }

   public static String titleFor(ModuleListElement var0) {
      return var0 instanceof OptimizationScreen && ((OptimizationScreen)var0).optActive ? "Optimization Settings" : "Yuki Settings";
   }

   private boolean menuVisible() {
      return !this.optActive && this.module == null && !this.field_678 && !this.field_677;
   }

   private void open() {
      playClick();
      this.savedRows = this.elementsList;
      this.savedApply = this.backButton;
      this.elementsList = this.optRows;
      this.backButton = this.hiddenApply;
      this.optActive = true;
      this.field_678 = true;
      this.field_56 = 0;
      this.field_55 = 0.0;
      this.yOffset = 0;
   }

   private void closeIfBack() {
      if (this.optActive && !this.field_678) {
         this.optActive = false;
         this.elementsList = this.savedRows;
         this.backButton = this.savedApply;
      }
   }

   private static void playClick() {
      Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
   }

   @Override
   public void handleDrawElement(int var1, int var2, float var3) {
      this.closeIfBack();
      super.handleDrawElement(var1, var2, var3);
      if (this.menuVisible()) {
         this.menuButton.setDimensions(this.x + 4, this.width + 4, this.y - 12, 18);
         this.menuButton.yOffset = this.field_56;
         this.menuButton.handleDrawElement(var1, var2, var3);
      }
   }

   @Override
   public void handleMouseClick(int var1, int var2, int var3) {
      if (this.optActive) {
         if (this.applyToAllTextButton.isMouseInside(var1, var2)) {
            super.handleMouseClick(var1, var2, var3);
         } else {
            for (AbstractModulesGuiElement var5 : this.optRows) {
               if (var5.isMouseInside(var1, var2)) {
                  var5.handleMouseClick(var1, var2, var3);
               }
            }
         }
      } else if (this.menuVisible() && this.menuButton.isMouseInside(var1, var2)) {
         this.open();
      } else {
         super.handleMouseClick(var1, var2, var3);
      }
   }
}
