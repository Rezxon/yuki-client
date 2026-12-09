package com.cheatbreaker.client.ui.mainmenu.element;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.ColorFade;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;

public class TextButtonElement extends AbstractElement {
   private final String string;
   private final ColorFade colorFade;

   public TextButtonElement(String string) {
      this.string = string;
      this.colorFade = new ColorFade(-1879048193, -1);
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      float var10002 = this.x + (float)6;
      float var10003 = this.y + (float)6;
      CheatBreaker.getInstance().robotoBold14px.drawString(this.string, var10002, var10003, this.colorFade.get(this.isMouseInside(f, f2) && bl).getRGB());
   }
}
