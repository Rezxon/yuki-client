package com.cheatbreaker.client.ui.element.type.custom;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.element.module.ModulesGuiButtonElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

public class KeybindElement extends AbstractModulesGuiElement {
   private Setting setting;
   private ModulesGuiButtonElement modulesGuiButtonElement;
   private boolean field_576 = false;

   public KeybindElement(Setting cBSetting, float f) {
      super(f);
      this.setting = cBSetting;
      this.height = 12;
      this.modulesGuiButtonElement = new ModulesGuiButtonElement(
         CheatBreaker.getInstance().playBold18px,
         null,
         Keyboard.getKeyName((Integer)cBSetting.getValue()),
         this.x + this.y - 100,
         this.width,
         96,
         18,
         -9442858,
         f
      );
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean var4 = (float)mouseX > (float)(this.x + this.y - 48) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 10) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 10 + this.yOffset) * this.scale;
      boolean var5 = (float)mouseX > (float)(this.x + this.y - 92) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 48) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 10 + this.yOffset) * this.scale;
      CheatBreaker.getInstance()
         .ubuntuMedium16px
         .drawString(this.setting.getLabel().toUpperCase(), (float)(this.x + 10), (float)(this.width + 4), !var5 && !var4 ? -1895825408 : -1090519040);
      if (this.field_576 && Keyboard.getEventKeyState()) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.setting.setValue(Keyboard.getEventKey());
         this.modulesGuiButtonElement.displayString = Keyboard.getKeyName((Integer)this.setting.getValue());
         this.field_576 = false;
      }

      this.modulesGuiButtonElement.yOffset = this.yOffset;
      this.modulesGuiButtonElement.setDimensions(this.x + this.y - 100, this.width, 96, 18);
      this.modulesGuiButtonElement.handleDrawElement(mouseX, mouseY, partialTicks);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      if (this.modulesGuiButtonElement.isMouseInside(mouseX, mouseY)) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.field_576 = true;
         this.modulesGuiButtonElement.displayString = "<PRESS ANY KEY>";
      }
   }
}
