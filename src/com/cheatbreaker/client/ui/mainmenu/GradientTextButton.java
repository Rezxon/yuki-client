package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.ColorFade;
import com.cheatbreaker.client.ui.util.RenderUtil;

public class GradientTextButton extends AbstractElement {
   private String string;
   private final ColorFade colorFade;
   private final ColorFade colorFade2;
   private final ColorFade colorFade3;
   private int[] intArray;

   public GradientTextButton(String string) {
      this.string = string;
      this.colorFade = new ColorFade(-14277082, -11493284);
      this.colorFade2 = new ColorFade(-13487566, -10176146);
      this.colorFade3 = new ColorFade(-14013910, -11164318);
   }

   public void method_359() {
      this.method_363(new int[]{-11119018, -11493284, -10329502, -10176146, -11579569, -11164318});
   }

   public void method_364() {
      this.method_363(new int[]{-11493284, -11493284, -10176146, -10176146, -11164318, -11164318});
   }

   public void method_361() {
      this.method_363(new int[]{-14277082, -11493284, -13487566, -10176146, -14013910, -11164318});
   }

   private void method_363(int[] arrn) {
      this.intArray = arrn;
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      boolean var4 = bl && this.isMouseInside(f, f2);
      if (this.intArray != null && this.colorFade.method_234()) {
         this.colorFade.method_327(this.intArray[0]);
         this.colorFade.method_326(this.intArray[1]);
         this.colorFade2.method_327(this.intArray[2]);
         this.colorFade2.method_326(this.intArray[3]);
         this.colorFade3.method_327(this.intArray[4]);
         this.colorFade3.method_326(this.intArray[5]);
         this.intArray = null;
      }

      RenderUtil.method_497(
         this.x,
         this.y,
         this.x + this.width,
         this.y + this.height,
         this.colorFade.get(var4).getRGB(),
         this.colorFade2.get(var4).getRGB(),
         this.colorFade3.get(var4).getRGB()
      );
      float var10002 = this.x + this.width / 2.0F;
      float var10003 = this.y + 2.0F;
      CheatBreaker.getInstance().robotoRegular13px.drawCenteredString(this.string, var10002, var10003, -1);
   }

   public void method_360(float f, float f2, boolean bl) {
      this.handleElementDraw(f, f2, bl);
   }

   public void method_357(float f, float f2, boolean bl) {
      this.handleElementDraw(f, f2, bl);
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      return !bl ? false : false;
   }

   public String method_358() {
      return this.string;
   }

   public void method_362(String string) {
      this.string = string;
   }
}
