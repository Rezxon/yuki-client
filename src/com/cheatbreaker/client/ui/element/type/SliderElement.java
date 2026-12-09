package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class SliderElement extends AbstractModulesGuiElement {
   private Setting setting;
   private float field_562 = -1.0F;
   private float val;
   private boolean interacting = false;

   public SliderElement(Setting cBSetting, float f) {
      super(f);
      this.setting = cBSetting;
      this.height = 14;
      this.field_562 = Float.parseFloat("" + cBSetting.getValue());
   }

   private int sliderWidth() {
      int w = (int)(this.y * 0.32F);
      if (w < 56) w = 56;
      if (w > 130) w = 130;
      if (w > this.y - 90) w = Math.max(40, this.y - 90);
      return w;
   }

   private int sliderLeft() {
      return this.x + this.y - 10 - sliderWidth();
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      int sw = sliderWidth();
      int sl = sliderLeft();
      boolean var5 = (float)mouseX > (float)sl * this.scale
         && (float)mouseX < (float)(sl + sw) * this.scale
         && (float)mouseY > (float)(this.width + 2 + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 12 + this.yOffset) * this.scale;
      if (button == 0) {
         this.interacting = var5;
         if (this.interacting) {
            Keyboard.enableRepeatEvents(true);
         } else {
            Keyboard.enableRepeatEvents(false);
         }
      }
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean hovered = (float)mouseX > (float)this.x * this.scale && (float)mouseX < (float)(this.x + this.y) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale && (float)mouseY < (float)(this.width + 14 + this.yOffset) * this.scale;
      int sw = sliderWidth();
      int sl = sliderLeft();
      float min = ((Number)this.setting.method_466()).floatValue();
      float max = ((Number)this.setting.method_465()).floatValue();
      float range = max - min;
      if (range <= 0.0F) range = 1.0F;

      if (this.interacting && Mouse.isButtonDown(0)) {
         float rel = ((float)mouseX / this.scale - (float)sl) / (float)sw;
         if (rel < 0.0F) rel = 0.0F;
         if (rel > 1.0F) rel = 1.0F;
         this.val = min + rel * range;
         if (this.setting.getType() == Setting.Type.INT) {
            this.val = (float)Math.round(this.val);
         } else {
            this.val = (float)(Math.round(this.val * 100.0F) / 100.0F);
         }
         if (this.val < min) this.val = min;
         if (this.val > max) this.val = max;
         if (this.field_562 != this.val) {
            this.setting.setValue(this.setting.getType() == Setting.Type.INT ? Integer.valueOf((int)this.val) : Float.valueOf(this.val));
            this.field_562 = this.val;
         }
      } else {
         this.interacting = false;
         this.val = ((Number)this.setting.getValue()).floatValue();
         this.field_562 = this.val;
      }

      float normalized = (this.val - min) / range;
      if (normalized < 0.0F) normalized = 0.0F;
      if (normalized > 1.0F) normalized = 1.0F;
      int fill = (int)((float)sw * normalized);

      String valueStr = this.setting.getType() == Setting.Type.INT ? String.valueOf((int)this.val) : String.format("%.2f", this.val);
      int valueW = ClientRef.cb.ubuntuMedium16px.getStringWidth(valueStr);
      int valueX = sl - 6 - valueW;
      int labelMax = Math.max(30, valueX - (this.x + 12) - 4);
      String label = trim(ClientRef.cb.ubuntuMedium16px, this.setting.getLabel().toUpperCase(), labelMax);

      ClientRef.cb.ubuntuMedium16px.drawString(label, (float)(this.x + 10), (float)(this.width + 3), -1895825408);
      ClientRef.cb.ubuntuMedium16px.drawString(valueStr, (float)valueX, (float)(this.width + 3), -1358954496);

      // slider track
      Gui.drawRect((float)sl, (float)(this.width + 5), (float)(sl + sw), (float)(this.width + 9), 0x33000000);
      // filled
      if (fill > 0) {
         Gui.drawRect((float)sl, (float)(this.width + 5), (float)(sl + fill), (float)(this.width + 9), -12418828);
      }
      // knob
      int knobX = sl + fill;
      if (knobX < sl + 2) knobX = sl + 2;
      if (knobX > sl + sw - 2) knobX = sl + sw - 2;
      Gui.drawRect((float)(knobX - 2), (float)(this.width + 4), (float)(knobX + 2), (float)(this.width + 10), -1);
      if (hovered && this.setting.getDescription() != null && this.setting.getDescription().length() > 0) {
         String desc = this.setting.getDescription();
         int tw = ClientRef.cb.ubuntuMedium16px.getStringWidth(desc);
         int tx = mouseX / 2 + 8;
         int ty = mouseY / 2 - 14;
         net.minecraft.client.gui.Gui.drawRect((float)(tx - 3), (float)(ty - 2), (float)(tx + tw + 3), (float)(ty + 10), -1879048192);
         ClientRef.cb.ubuntuMedium16px.drawString(desc, (float)tx, (float)ty, -1);
      }
   }

   private static String trim(com.cheatbreaker.client.ui.util.font.CBFontRenderer r, String s, int maxW) {
      if (s == null) return "";
      if (maxW <= 0) return "";
      if (r.getStringWidth(s) <= maxW) return s;
      String dots = "...";
      int dotsW = r.getStringWidth(dots);
      String t = s;
      while (t.length() > 0 && r.getStringWidth(t) + dotsW > maxW) {
         t = t.substring(0, t.length() - 1);
      }
      return t.length() == 0 ? "" : t + dots;
   }
}
