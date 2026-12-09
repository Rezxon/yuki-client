package net.minecraft.client.renderer;

import net.minecraft.client.renderer.texture.Stitcher;

public class StitcherException extends RuntimeException {
   private final Stitcher.Holder field_98149_a;

   public StitcherException(Stitcher.Holder par1, String par2) {
      super(par2);
      this.field_98149_a = par1;
   }
}
