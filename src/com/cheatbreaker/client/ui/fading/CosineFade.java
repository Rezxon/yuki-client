package com.cheatbreaker.client.ui.fading;

public class CosineFade extends FloatFade {
   public CosineFade(long l) {
      super(l, 0.0F);
   }

   @Override
   public float getValue() {
      float var1 = super.getValue();
      float var2 = var1 * 2.0F - 1.0F;
      return (float)(Math.cos((double)var2 * 0.6666667F * 4.712388839944558) + 1.0) / 2.0F;
   }
}
