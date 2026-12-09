package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.opengl.GL11;

public class MainMenuButton extends GuiButton {
   private boolean field_342 = true;

   public MainMenuButton(int var1, int var2, int var3, int var4, int var5, String var6, boolean var7) {
      this(var1, var2, var3, var4, var5, var6);
      this.field_342 = var7;
   }

   public MainMenuButton(int var1, int var2, int var3, int var4, int var5, String var6) {
      super(var1, var2, var3, var4, var5, var6);
   }

   @Override
   public void drawButton(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         FontRenderer var4 = var1.fontRendererObj;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = var2 >= this.xPosition && var3 >= this.yPosition && var2 < this.xPosition + this.width && var3 < this.yPosition + this.height;
         int var5 = this.getHoverState(this.hovered);
         if (this.field_342) {
            Gui.drawRect(
               (float)this.xPosition,
               (float)this.yPosition,
               (float)(this.xPosition + this.width),
               (float)(this.yPosition + this.height),
               this.hovered ? -15395563 : -14540254
            );
         }

         this.mouseDragged(var1, var2, var3);
         int var6 = -3092272;
         if (!this.enabled) {
            var6 = -986896;
         } else if (this.hovered) {
            var6 = -1;
         }

         float var10002 = (float)(this.xPosition + this.width / 2);
         float var10003 = (float)(this.yPosition + this.height / 2 - (this.field_342 ? 5 : 4));
         CheatBreaker.getInstance().playRegular14px.drawCenteredString(this.displayString, var10002, var10003, var6);
      }
   }
}
