package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntitySplashFX extends EntityRainFX {
   public EntitySplashFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4);
      this.particleGravity = 0.046808507F * 0.8545455F;
      this.nextTextureIndexX();
      if (par6 == 0.0 && (par5 != 0.0 || par7 != 0.0)) {
         this.motionX = par5;
         this.motionY = par6 + 0.2919999958229066 * 0.34246576F;
         this.motionZ = par7;
      }
   }
}
