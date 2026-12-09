package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

/**
 * Settings row used for the KeyMod text value. The regular string rows do not
 * render an editor, so this row opens {@link KeyModTextScreen} instead.
 */
public class KeyModTextElement extends AbstractModulesGuiElement {
   private final Setting setting;

   public KeyModTextElement(Setting setting, float scale) {
      super(scale);
      this.setting = setting;
      this.height = 14;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean hovered = this.isMouseInside(mouseX, mouseY);
      int color = hovered ? -1090519040 : -1895825408;
      ClientRef.cb.ubuntuMedium16px.drawString(this.setting.getLabel().toUpperCase(), (float)(this.x + 10), (float)(this.width + 2), color);
      String value = String.valueOf(this.setting.getValue());
      if (value.isEmpty()) {
         value = "(empty)";
      }

      int valueWidth = ClientRef.cb.ubuntuMedium16px.getStringWidth(value);
      int right = this.x + this.y - 10;
      ClientRef.cb.ubuntuMedium16px.drawString(value, (float)(right - valueWidth), (float)(this.width + 2), color);
      if (hovered) {
         Gui.drawRect((float)(this.x + 8), (float)(this.width + 12), (float)right, (float)(this.width + 13), -12418828);
      }
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      if (button != 0) {
         return;
      }

      Minecraft minecraft = Minecraft.getMinecraft();
      minecraft.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
      minecraft.displayGuiScreen(new KeyModTextScreen(minecraft.currentScreen, this.setting));
   }

   public Setting getSetting() {
      return this.setting;
   }
}
