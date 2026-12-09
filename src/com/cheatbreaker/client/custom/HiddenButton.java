package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.ui.element.module.ModulesGuiButtonElement;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;

public class HiddenButton extends ModulesGuiButtonElement {
   public HiddenButton(CBFontRenderer var1, float var2) {
      super(var1, null, "", 0, 0, 0, 0, 0, var2);
   }

   @Override
   public void handleDrawElement(int var1, int var2, float var3) {
   }

   @Override
   public void handleMouseClick(int var1, int var2, int var3) {
   }

   @Override
   public boolean isMouseInside(int var1, int var2) {
      return false;
   }
}
