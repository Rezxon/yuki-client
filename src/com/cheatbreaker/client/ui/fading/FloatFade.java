package com.cheatbreaker.client.ui.fading;

public class FloatFade extends AbstractFade {
   public FloatFade(long l) {
      super(l, 1.0F);
   }

   public FloatFade(long l, float f) {
      super(l, f);
   }

   @Override
   public float getValue() {
      return (float)(this.field_70 - this.method_251()) / (float)this.field_70;
   }
}
