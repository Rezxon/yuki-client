package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.gui.Gui;

public class LabelElement extends AbstractModulesGuiElement {
   private Setting modSetting;
   public final CheatBreaker cb;

   public LabelElement(Setting cBSetting, float f) {
      super(f);
      this.cb = ClientRef.cb;
      this.modSetting = cBSetting;
      this.height = 12;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      this.cb.ubuntuMedium16px.drawString(((String)this.modSetting.getValue()).toUpperCase(), (float)(this.x + 2), (float)(this.width + 2), 1862270976);
      Gui.drawRect((float)(this.x + 2), (float)(this.width + this.height - 1), (float)(this.x + this.y / 2 - 20), (float)(this.width + this.height), 523185967);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
   }

   public Setting getModSetting() {
      return this.modSetting;
   }
}
