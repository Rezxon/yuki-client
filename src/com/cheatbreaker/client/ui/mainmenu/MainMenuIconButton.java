package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class MainMenuIconButton extends GuiButton {
   private boolean field_892 = true;
   private ResourceLocation resourceLocation;

   public MainMenuIconButton(int var1, ResourceLocation var2, int var3, int var4, int var5, int var6, String var7, boolean var8) {
      this(var1, var3, var4, var5, var6, var7);
      this.field_892 = var8;
      this.resourceLocation = var2;
   }

   public MainMenuIconButton(int var1, int var2, int var3, int var4, int var5, String var6) {
      super(var1, var2, var3, var4, var5, var6);
   }

   @Override
   public void drawButton(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         FontRenderer var4 = var1.fontRendererObj;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = var2 >= this.xPosition && var3 >= this.yPosition && var2 < this.xPosition + this.width && var3 < this.yPosition + this.height;
         int var5 = this.getHoverState(this.hovered);
         if (this.field_892) {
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
         float var10003 = (float)(this.yPosition + this.height / 2 - (this.field_892 ? 6 : 5));
         CheatBreaker.getInstance().playRegular14px.drawCenteredString(this.displayString, var10002, var10003, var6);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0363636F * 0.2894737F);
         RenderUtil.drawIcon(this.resourceLocation, (float)7, (float)(this.xPosition + this.width - 20), (float)(this.yPosition + 5));
      }
   }
}
