package com.cheatbreaker.client.module.type.keystrokes;

import com.cheatbreaker.client.ui.module.CBModulesGui;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class Key {
   private String displayString;
   private int keyCode;
   private float width;
   private float height;
   private boolean pressed;
   private long lastPressed;
   private Color pressedColor;
   private Color unpressedColor;

   public Key(String var1, int var2, float var3, float var4) {
      this.displayString = var1;
      this.keyCode = var2;
      this.width = var3;
      this.height = var4;
   }

   public void render(float n, float n2, int n3, int n4, int n5, int n6) {
      Minecraft var7 = Minecraft.getMinecraft();
      int var8 = this.keyCode != -99 && this.keyCode != -100 ? -1 : (this.keyCode == -99 ? 0 : 1);
      boolean var9 = (var7.currentScreen == null || var7.currentScreen instanceof GuiContainer || var7.currentScreen instanceof CBModulesGui)
         && (var8 == -1 ? Keyboard.isKeyDown(this.keyCode) : Mouse.isButtonDown(var8));
      if (var9 && !this.pressed) {
         this.pressed = true;
         this.lastPressed = System.currentTimeMillis();
         this.pressedColor = new Color(n5, true);
         this.unpressedColor = new Color(n6, true);
      } else if (this.pressed && !var9) {
         this.pressed = false;
         this.lastPressed = System.currentTimeMillis();
         this.pressedColor = new Color(n6, true);
         this.unpressedColor = new Color(n5, true);
      }

      float var11 = (float)75;
      int var10;
      if ((float)(System.currentTimeMillis() - this.lastPressed) < var11) {
         float var12 = (float)(System.currentTimeMillis() - this.lastPressed);
         float var13 = var12 / var11;
         int var14 = (int)Math.abs(var13 * (float)this.unpressedColor.getRed() + (1.0F - var13) * (float)this.pressedColor.getRed());
         int var15 = (int)Math.abs(var13 * (float)this.unpressedColor.getGreen() + (1.0F - var13) * (float)this.pressedColor.getGreen());
         int var16 = (int)Math.abs(var13 * (float)this.unpressedColor.getBlue() + (1.0F - var13) * (float)this.pressedColor.getBlue());
         int var17 = (int)Math.abs(var13 * (float)this.unpressedColor.getAlpha() + (1.0F - var13) * (float)this.pressedColor.getAlpha());
         var10 = new Color(var14, var15, var16, var17).getRGB();
      } else {
         var10 = var9 ? n6 : n5;
      }

      Gui.drawRect(n, n2, n + this.width, n2 + this.height, var10);
      if (this.keyCode == var7.gameSettings.keyBindJump.getKeyCode()) {
         Gui.drawRect(
            n + this.width / 2.0F - this.width / (float)8,
            n2 + (float)3,
            n + this.width / 2.0F + this.width / (float)8,
            n2 + (float)4,
            0xFF000000 | (var9 ? n4 : n3)
         );
      } else {
         var7.fontRendererObj
            .drawCenteredStringWithShadow(
               this.displayString, n + this.width / 2.0F, n2 + this.height / 2.0F - (float)(var7.fontRendererObj.FONT_HEIGHT / 2) + 1.0F, var9 ? n4 : n3
            );
      }
   }

   public void setKeyCode(int n) {
      this.keyCode = n;
   }

   public String getDisplayString() {
      return this.displayString;
   }

   public float getWidth() {
      return this.width;
   }

   public float getHeight() {
      return this.height;
   }

   public int getKeyCode() {
      return this.keyCode;
   }
}
