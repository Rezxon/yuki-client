package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.fading.AbstractFade;
import com.cheatbreaker.client.ui.fading.MinMaxFade;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Mouse;

public class HorizontalSliderElement extends AbstractElement {
   private final Setting setting;
   private final AbstractFade abstractFade;
   private Number number;

   public HorizontalSliderElement(Setting cBSetting) {
      this.setting = cBSetting;
      this.abstractFade = new MinMaxFade(300L);
      this.number = (Number)cBSetting.getValue();
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, -13158601);
      if (!this.abstractFade.method_235()) {
         this.number = (Number)this.setting.getValue();
      }

      float var4 = ((Number)this.setting.getValue()).floatValue();
      float var5 = ((Number)this.setting.method_466()).floatValue();
      float var6 = ((Number)this.setting.method_465()).floatValue();
      float var7 = var4 - this.number.floatValue();
      float var8 = (float)100 * ((this.number.floatValue() + var7 * this.abstractFade.method_242() - var5) / (var6 - var5));
      Gui.drawRect(this.x, this.y, this.x + this.width / (float)100 * var8, this.y + this.height, -52429);
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else {
         if (Mouse.isButtonDown(0) && this.isMouseInside(f, f2)) {
            this.abstractFade.method_246();
            this.number = (Number)this.setting.getValue();
            float var5 = ((Number)this.setting.method_466()).floatValue();
            float var6 = ((Number)this.setting.method_465()).floatValue();
            if (f - this.x > this.width / 2.0F) {
               f += 2.0F;
            }

            float var7 = var5 + (f - this.x) * ((var6 - var5) / this.width);
            switch (this.setting.getType()) {
               case INT:
                  this.setting.setValue(this.setValue(Integer.parseInt((int)var7 + "")));
                  break;
               case FLOAT:
                  this.setting.setValue(this.setValue(var7));
                  break;
               case DOUBLE:
                  this.setting.setValue(this.setValue(Double.parseDouble((double)var7 + "")));
            }
         }

         return super.handleElementMouseClicked(f, f2, n, bl);
      }
   }

   private Object setValue(Object object) {
      try {
         return object;
      } catch (ClassCastException var3) {
         return null;
      }
   }

   public Setting method_257() {
      return this.setting;
   }
}
