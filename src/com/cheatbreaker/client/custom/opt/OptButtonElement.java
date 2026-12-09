package com.cheatbreaker.client.custom.opt;

import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.gui.Gui;

public class OptButtonElement extends AbstractModulesGuiElement {
   private final String label;
   private final Runnable onClick;
   private final int accent;
   private boolean enabled = true;

   public OptButtonElement(String label, int accent, float scale, Runnable onClick) {
      super(scale);
      this.label = label;
      this.accent = accent;
      this.onClick = onClick;
      this.height = 16;
   }

   public OptButtonElement setEnabled(boolean v) { this.enabled = v; return this; }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean hover = this.enabled && this.isMouseInside(mouseX, mouseY);
      int bg = hover ? 0xFF3A3A3A : 0xFF2A2A2A;
      int fg = this.enabled ? 0xFFE0E0E0 : 0xFF777777;
      Gui.drawRect((float)this.x, (float)this.width, (float)(this.x + this.y), (float)(this.width + this.height), bg);
      if (hover) Gui.drawRect((float)this.x, (float)(this.width + this.height - 1), (float)(this.x + this.y), (float)(this.width + this.height), accent);
      ClientRef.cb.ubuntuMedium16px.drawCenteredString(label.toUpperCase(), (float)(this.x + this.y / 2), (float)(this.width + 4), fg);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      if (this.enabled && this.isMouseInside(mouseX, mouseY) && button == 0 && onClick != null) onClick.run();
   }
}
