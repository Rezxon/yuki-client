package com.cheatbreaker.client.ui.mainmenu.element;

import com.cheatbreaker.client.ui.fading.ColorFade;
import com.cheatbreaker.client.ui.fading.MinMaxFade;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import net.minecraft.client.gui.Gui;

public class ArrowButtonElement extends AbstractElement {
   private final ColorFade colorFade = new ColorFade(520093696, 1056964608);
   private final ColorFade colorFade2 = new ColorFade(0, -1073741825);
   private final MinMaxFade minMaxFade = new MinMaxFade(750L);
   private boolean field_701;

   @Override
   public void handleElementDraw(float var1, float var2, boolean var3) {
      Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, this.colorFade.get(this.isMouseInside(var1, var2) && var3).getRGB());
   }

   @Override
   public boolean handleElementMouseClicked(float var1, float var2, int var3, boolean var4) {
      return !var4 ? false : false;
   }
}
