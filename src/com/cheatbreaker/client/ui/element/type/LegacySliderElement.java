package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class LegacySliderElement extends AbstractModulesGuiElement {
   private Setting setting;
   private float field_615 = (float)-1;
   private float field_616;
   private boolean field_617 = false;

   public LegacySliderElement(Setting var1, float var2) {
      super(var2);
      this.setting = var1;
      this.height = 14;
      this.field_615 = Float.parseFloat("" + var1.getValue());
   }

   @Override
   public void handleMouseClick(int var1, int var2, int var3) {
      short var4 = 170;
      boolean var5 = (float)var1 > (float)(this.x + 170) * this.scale
         && (float)var1 < (float)(this.x + 170 + var4 - 2) * this.scale
         && (float)var2 > (float)(this.width + 4 + this.yOffset) * this.scale
         && (float)var2 < (float)(this.width + 10 + this.yOffset) * this.scale;
      if (var3 == 0 && var5) {
         this.field_617 = true;
      }
   }

   @Override
   public void handleDrawElement(int var1, int var2, float var3) {
      short var4 = 148;
      float var5 = (float)(var4 - 18);
      CheatBreaker.getInstance().ubuntuMedium16px.drawString(this.setting.getLabel().toUpperCase(), (float)(this.x + 10), (float)(this.width + 2), -1895825408);
      if (this.field_617 && !Mouse.isButtonDown(0)) {
         this.field_617 = false;
      }

      Gui.drawRect(
         (float)this.x + 0.13043478F * 1376.1666F,
         (float)this.width + 2.2962964F * 2.3951612F,
         (float)this.x + 0.28169015F * 640.77496F + var5,
         (float)this.width + 1.4333333F * 5.930233F,
         -822083584
      );

      for (int var6 = 0; (float)var6 < var5; var6++) {
         int var7 = Color.HSBtoRGB((float)var6 / var5, 1.0F, 1.0F);
         Gui.drawRect((float)(this.x + 180 + var6), (float)(this.width + 6), (float)(this.x + 181 + var6), (float)(this.width + 8), var7);
      }

      float var15 = Float.parseFloat("" + this.setting.method_466());
      float var16 = Float.parseFloat("" + this.setting.method_465());
      if (this.field_617) {
         this.field_616 = (float)((double)(var15 + ((float)var1 - (float)(this.x + 180) * this.scale) * ((var16 - var15) / (var5 * this.scale))) * (double)100)
            / (float)100;
         if (this.setting.getType().equals(Setting.Type.INT)) {
            this.field_616 = (float)Math.round(this.field_616);
         }

         if (this.field_616 < var15) {
            this.field_616 = var15;
         } else if (this.field_616 > var16) {
            this.field_616 = var16;
         }

         switch (this.setting.getType()) {
            case INT:
               this.setting.setValue(Integer.parseInt((int)this.field_616 + ""));
               break;
            case FLOAT:
               this.setting.setValue(this.field_616);
               break;
            case DOUBLE:
               this.setting.setValue(Double.parseDouble(this.field_616 + ""));
         }
      }

      float var8 = Float.parseFloat(this.setting.getValue() + "");
      if (var8 < this.field_615) {
         var8 = this.field_615 - var8;
      } else {
         var8 -= this.field_615;
      }

      float var9 = ((var16 - var15) / (float)20 + var8 * (float)8) / (float)(Minecraft.debugFPS + 1);
      if ((double)var9 < 0.1590909F * 6.285714392759364E-4) {
         var9 = 3.163265E-5F * 3.1612904F;
      }

      float var10 = Float.parseFloat(this.setting.getValue() + "");
      if (this.field_615 < var10) {
         if (this.field_615 + var9 <= var10) {
            this.field_615 += var9;
         } else {
            this.field_615 = var10;
         }
      } else if (this.field_615 > var10) {
         if (this.field_615 - var9 >= var10) {
            this.field_615 -= var9;
         } else {
            this.field_615 = var10;
         }
      }

      double var11 = (double)((float)100 * ((this.field_615 - var15) / (var16 - var15)));
      GL11.glColor4f(0.38F * 0.65789473F, 0.4318182F * 1.0421052F, 1.0F, 1.0F);
      RenderUtil.method_493(
         (double)((float)this.x + 0.90217394F * 200.90361F) + (double)var5 * var11 / (double)100,
         (double)((float)this.width + 1.5890411F * 4.5625F),
         6.3333335F * 0.7105262979576137
      );
      float var13 = (Float)this.setting.getValue();
      int var14 = var13 == 0.0F ? -1 : Color.HSBtoRGB(var13, 1.0F, 1.0F);
      GL11.glColor4f((float)(var14 >> 16 & 0xFF) / (float)255, (float)(var14 >> 8 & 0xFF) / (float)255, (float)(var14 & 0xFF) / (float)255, 1.0F);
      RenderUtil.method_493(
         (double)((float)this.x + 1.5F * 120.833336F) + (double)var5 * var11 / (double)100,
         (double)((float)this.width + 0.2962963F * 24.46875F),
         11.137499864771966 * 0.24242425F
      );
   }
}
