package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import net.minecraft.client.gui.Gui;

public class ColorPickerColorElement extends AbstractModulesGuiElement {
   public int color;
   private float field_672;

   public ColorPickerColorElement(float var1, int var2, float var3) {
      super(var1);
      this.color = var2;
      this.field_672 = var3;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      Gui.drawRect((float)this.x, (float)this.width, (float)(this.x + this.y), (float)(this.width + this.height), -1358954496);
      Gui.drawRect((float)(this.x + 1), (float)(this.width + 1), (float)(this.x + this.y - 1), (float)(this.width + this.height - 1), this.color | 0xFF000000);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
   }
}
