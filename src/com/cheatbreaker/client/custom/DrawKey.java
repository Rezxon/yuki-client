package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.module.type.keystrokes.KeystrokesModule;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class DrawKey {
   private String displayString;
   private int keyCode;
   private float width;
   private float height;
   private float fadeTime;
   private boolean pressed;
   private long lastPressed;
   private Color pressedColor;
   private Color unpressedColor;

   public DrawKey(String string, int keyCode, float width, float height, float fadeTime) {
      this.displayString = string;
      this.keyCode = keyCode;
      this.width = width;
      this.height = height;
      this.fadeTime = fadeTime;
   }

   public void render(float x, float y, int textColor, int textColorPressed, int bgColor, int bgColorPressed, boolean textShadow) {
      Minecraft minecraft = Minecraft.getMinecraft();
      int button = this.keyCode != -99 && this.keyCode != -100 ? -1 : (this.keyCode == -99 ? 0 : 1);
      boolean pressed = (minecraft.currentScreen == null || minecraft.currentScreen instanceof GuiContainer || minecraft.currentScreen instanceof CBModulesGui)
         && (button != -1 ? Mouse.isButtonDown(button) : Keyboard.isKeyDown(this.keyCode));
      if (pressed && !this.pressed) {
         this.pressed = true;
         this.lastPressed = System.currentTimeMillis();
         this.pressedColor = new Color(bgColor, true);
         this.unpressedColor = new Color(bgColorPressed, true);
      } else if (this.pressed && !pressed) {
         this.pressed = false;
         this.lastPressed = System.currentTimeMillis();
         this.pressedColor = new Color(bgColorPressed, true);
         this.unpressedColor = new Color(bgColor, true);
      }

      float fade = this.fadeTime;
      int rgb;
      if ((float)(System.currentTimeMillis() - this.lastPressed) < fade) {
         float n6 = (float)(System.currentTimeMillis() - this.lastPressed) / fade;
         rgb = new Color(
               (int)Math.abs(n6 * (float)this.unpressedColor.getRed() + (1.0F - n6) * (float)this.pressedColor.getRed()),
               (int)Math.abs(n6 * (float)this.unpressedColor.getGreen() + (1.0F - n6) * (float)this.pressedColor.getGreen()),
               (int)Math.abs(n6 * (float)this.unpressedColor.getBlue() + (1.0F - n6) * (float)this.pressedColor.getBlue()),
               (int)Math.abs(n6 * (float)this.unpressedColor.getAlpha() + (1.0F - n6) * (float)this.pressedColor.getAlpha())
            )
            .getRGB();
      } else {
         rgb = pressed ? bgColorPressed : bgColor;
      }

      Gui.drawRect(x, y, x + this.width, y + this.height, rgb);
      if (this.keyCode == minecraft.gameSettings.keyBindJump.getKeyCode()) {
         if (textShadow) {
            Gui.drawRect(
               x + this.width / 2.0F - this.width / 8.0F + 1.0F,
               y + 4.0F,
               x + this.width / 2.0F + this.width / 8.0F + 1.0F,
               y + 5.0F,
               0xFF000000
                  | (
                     pressed
                        ? new Color(textColorPressed >> 16 & 63, textColorPressed >> 8 & 63, textColorPressed & 63, textColorPressed >> 24 & 63).getRGB()
                        : new Color(textColor >> 16 & 63, textColor >> 8 & 63, textColor & 63, textColor >> 24 & 63).getRGB()
                  )
            );
         }

         Gui.drawRect(
            x + this.width / 2.0F - this.width / 8.0F,
            y + 3.0F,
            x + this.width / 2.0F + this.width / 8.0F,
            y + 4.0F,
            0xFF000000 | (pressed ? textColorPressed : textColor)
         );
      } else if ((Boolean)KeystrokesModule.legacyPostition.getValue()) {
         minecraft.fontRendererObj
            .drawString(
               this.displayString,
               x + this.width / 2.0F - (float)(minecraft.fontRendererObj.getStringWidth(this.displayString) / 2),
               y + this.height / 2.0F - (float)(minecraft.fontRendererObj.FONT_HEIGHT / 2) + 1.0F,
               pressed ? textColorPressed : textColor,
               textShadow
            );
      } else {
         minecraft.fontRendererObj
            .drawString(
               this.displayString,
               x + this.width / 2.0F - (float)(minecraft.fontRendererObj.getStringWidth(this.displayString) / 2) + 0.26F,
               y + this.height / 2.0F - (float)(minecraft.fontRendererObj.FONT_HEIGHT / 2) + 0.65F,
               pressed ? textColorPressed : textColor,
               textShadow
            );
      }
   }

   public void setKeyCode(int key) {
      this.keyCode = key;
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
