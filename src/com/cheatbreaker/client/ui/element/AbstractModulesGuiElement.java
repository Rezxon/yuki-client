package com.cheatbreaker.client.ui.element;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import net.minecraft.client.Minecraft;

public abstract class AbstractModulesGuiElement {
   public float scale;
   public int yOffset = 0;
   public int x;
   public int width;
   public int y;
   public int height;
   public Setting something;

   public AbstractModulesGuiElement(float scaleFactor) {
      this.scale = scaleFactor;
   }

   public void setDimensions(int x, int y, int width, int height) {
      this.x = x;
      this.width = y;
      this.y = width;
      this.height = height;
   }

   public abstract void handleDrawElement(int mouseX, int mouseY, float partialTicks);

   public abstract void handleMouseClick(int mouseX, int mouseY, int button);

   public boolean isMouseInside(int mouseX, int mouseY) {
      return (float)mouseX > (float)this.x * this.scale
         && (float)mouseX < (float)(this.x + this.y) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + this.height + this.yOffset) * this.scale
         && Minecraft.getMinecraft().currentScreen instanceof CBModulesGui;
   }

   public void onScroll(int n) {
   }

   public int getHeight() {
      return this.height;
   }
}
