package com.cheatbreaker.client.ui.fading;

import java.awt.Color;

public class ColorFade extends ExponentialFade {
   private int field_668;
   private int field_669;
   private boolean switched;
   private Color color;
   private Color color2;

   public ColorFade(long l, int n, int n2) {
      super(l);
      this.field_668 = n;
      this.field_669 = n2;
   }

   public ColorFade(int n, int n2) {
      this(175L, n, n2);
   }

   public Color get(boolean bl) {
      Color var2 = new Color(bl ? this.field_669 : this.field_668, true);
      if (bl && !this.switched) {
         this.switched = true;
         this.color = new Color(this.field_668, true);
         this.color2 = new Color(this.field_669, true);
         this.method_246();
      } else if (this.switched && !bl) {
         this.switched = false;
         this.color = new Color(this.field_669, true);
         this.color2 = new Color(this.field_668, true);
         this.method_246();
      }

      if (this.method_237()) {
         float var3 = super.method_242();
         int var4 = (int)Math.abs(var3 * (float)this.color2.getRed() + (1.0F - var3) * (float)this.color.getRed());
         int var5 = (int)Math.abs(var3 * (float)this.color2.getGreen() + (1.0F - var3) * (float)this.color.getGreen());
         int var6 = (int)Math.abs(var3 * (float)this.color2.getBlue() + (1.0F - var3) * (float)this.color.getBlue());
         int var7 = (int)Math.abs(var3 * (float)this.color2.getAlpha() + (1.0F - var3) * (float)this.color.getAlpha());
         var2 = new Color(var4, var5, var6, var7);
      }

      return var2;
   }

   public void method_327(int n) {
      this.field_668 = n;
   }

   public void method_326(int n) {
      this.field_669 = n;
   }
}
