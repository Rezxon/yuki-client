package com.cheatbreaker.client.ui.fading;

public class ExponentialFade extends FloatFade {
   public ExponentialFade(long l) {
      super(l);
   }

   @Override
   public float getValue() {
      float var1 = super.getValue();
      return (float)Math.pow((double)(var1 * (2.0F - var1)), 1.0);
   }
}
