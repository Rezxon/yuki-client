package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntityExplodeFX extends EntityFX {
   public EntityExplodeFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.motionX = par5 + (double)((float)(Math.random() * (double)2 - 1.0) * 0.084375F * 0.5925926F);
      this.motionY = par6 + (double)((float)(Math.random() * (double)2 - 1.0) * 0.516129F * 0.096875004F);
      this.motionZ = par7 + (double)((float)(Math.random() * (double)2 - 1.0) * 0.07777778F * 0.64285713F);
      this.particleRed = this.particleGreen = this.particleBlue = this.rand.nextFloat() * 0.9285714F * 0.32307693F + 0.8181818F * 0.85555553F;
      this.particleScale = this.rand.nextFloat() * this.rand.nextFloat() * (float)6 + 1.0F;
      this.particleMaxAge = (int)((double)16 / ((double)this.rand.nextFloat() * 1.1462686240845688 * 0.6979167F + 1.4166666F * 0.14117647454812876)) + 2;
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      this.motionY += 3.142857F * 0.001272727300312894;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.2620253174222064 * 3.4347825F;
      this.motionY *= 0.9F * 1.0;
      this.motionZ *= 4.499999813735488 * 0.2F;
      if (this.onGround) {
         this.motionX *= 37.0999988153577 * 0.018867925F;
         this.motionZ *= 0.33939393361409503 * 2.0625;
      }
   }
}
