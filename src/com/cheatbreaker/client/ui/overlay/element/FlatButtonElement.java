package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import net.minecraft.client.gui.Gui;

public class FlatButtonElement extends AbstractElement {
   private String string;

   public FlatButtonElement(String string) {
      this.string = string;
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      this.method_256(this.string, f, f2, bl);
   }

   public void method_256(String string, float f, float f2, boolean bl) {
      Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, bl && this.isMouseInside(f, f2) ? -16747106 : -13158601);
      float var10002 = this.x + this.width / 2.0F;
      CheatBreaker.getInstance().playRegular16px.drawCenteredString(string, var10002, this.y + this.height / 2.0F - (float)5, -1);
   }

   @Override
   public boolean handleElementMouseClicked(float var1, float var2, int var3, boolean var4) {
      return !var4 ? false : false;
   }

   public String method_254() {
      return this.string;
   }

   public void method_255(String string) {
      this.string = string;
   }
}
