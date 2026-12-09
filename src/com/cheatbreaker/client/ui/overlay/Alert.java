package com.cheatbreaker.client.ui.overlay;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.AbstractFade;
import com.cheatbreaker.client.ui.fading.FloatFade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

public class Alert {
   private final AbstractFade fade = new FloatFade(275L);
   private static final int field_870 = 140;
   private static final int field_871 = 55;
   private boolean showTitleBar;
   private float x;
   private float lastHeight;
   private float height;
   private final String string;
   private final String[] lines;
   private final long createdTime;

   public Alert(String string, String[] arrstring, float f, float f2) {
      this.string = string;
      this.lines = arrstring;
      this.x = f;
      this.height = f2;
      this.lastHeight = f2;
      this.createdTime = System.currentTimeMillis();
   }

   public void drawAlert() {
      float var1 = this.lastHeight - (this.lastHeight - this.height) * this.fade.method_242();
      if (this.showTitleBar) {
         Gui.drawGradientRect(this.x, var1, this.x + (float)140, var1 + (float)55, -819057106, -822083584);

         for (int var2 = 0; var2 < this.lines.length && var2 <= 3; var2++) {
            String var10001 = this.lines[var2];
            float var10002 = this.x + (float)4;
            CheatBreaker.getInstance().playRegular16px.drawString(var10001, var10002, var1 + (float)4 + (float)(var2 * 10), -1);
         }
      } else {
         Gui.drawGradientRect(this.x, var1, this.x + (float)140, var1 + (float)55, -819057106, -822083584);
         double var5 = (double)(this.x + (float)4);
         CheatBreaker.getInstance().playRegular16px.drawStringWithShadow(this.string, var5, (double)(var1 + (float)4), -1);
         Gui.drawRect(this.x + (float)4, var1 + 1.0F * 14.5F, this.x + (float)140 - (float)5, var1 + (float)15, 777936478);

         for (int var3 = 0; var3 < this.lines.length && var3 <= 2; var3++) {
            String var4 = this.lines[var3];
            float var6 = this.x + (float)4;
            CheatBreaker.getInstance().playRegular16px.drawString(var4, var6, var1 + (float)17 + (float)(var3 * 10), -1);
         }
      }

      if (!(Minecraft.getMinecraft().currentScreen instanceof OverlayGui)) {
         CheatBreaker.getInstance().playRegular16px.drawString("Press Shift + Tab", this.x + (float)4, var1 + (float)method_561() - (float)12, 1879048191);
      }
   }

   public void method_567(float f) {
      this.lastHeight = this.height;
      this.height = f;
      this.fade.method_246();
   }

   public boolean method_566() {
      return !this.fade.method_235() || this.fade.method_234();
   }

   public boolean method_564() {
      return System.currentTimeMillis() - this.createdTime > 3500L;
   }

   public static void displayMessage(String string, String string2) {
      OverlayGui.getInstance().queueAlert(string, string2);
   }

   public static void showTitleBar(String string) {
      OverlayGui.getInstance().setSection(string);
   }

   public static int method_562() {
      return 140;
   }

   public static int method_561() {
      return 55;
   }

   public void showTitleBar(boolean bl) {
      this.showTitleBar = bl;
   }

   public float getX() {
      return this.x;
   }

   public float getLastHeight() {
      return this.lastHeight;
   }

   public float getMaxHeight() {
      return this.height;
   }

   public void setX(float f) {
      this.x = f;
   }

   public void setLastHeight(float f) {
      this.lastHeight = f;
   }

   public void setHeight(float f) {
      this.height = f;
   }
}
