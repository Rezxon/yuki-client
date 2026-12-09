package com.cheatbreaker.client.ui.fading;

public class MinMaxFade extends FloatFade {
   public MinMaxFade(long l) {
      super(l);
   }

   @Override
   public float getValue() {
      float var1 = super.getValue();
      return (double)var1 < 0.2558139478148095 * 1.9545455F ? 2.0F * var1 * var1 : (float)-1 + ((float)4 - 2.0F * var1) * var1;
   }
}
