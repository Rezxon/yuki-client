package com.cheatbreaker.client.ui;

import net.minecraft.client.gui.Gui;

public class EmptyGui extends AbstractGui {
   @Override
   public void drawMenu(float var1, float var2) {
      boolean var3 = var1 >= (float)50 && var1 <= (float)150 && var2 >= (float)50 && var2 <= (float)150;
      Gui.drawRect((float)50, (float)50, (float)150, (float)150, var3 ? -13390029 : -5295309);
   }

   @Override
   public void onMouseClicked(float var1, float var2, int var3) {
   }

   @Override
   public void onMouseReleased(float var1, float var2, int var3) {
   }
}
