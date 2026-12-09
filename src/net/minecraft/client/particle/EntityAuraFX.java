package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntityAuraFX extends EntityFX {
   public EntityAuraFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      float var14 = this.rand.nextFloat() * 0.30232558F * 0.33076924F + 0.20357142F * 0.98245615F;
      this.particleRed = var14;
      this.particleGreen = var14;
      this.particleBlue = var14;
      this.setParticleTextureIndex(0);
      this.setSize(0.013260869F * 1.5081967F, 11.333333F * 0.0017647059F);
      this.particleScale = this.particleScale * (this.rand.nextFloat() * 0.375F * 1.6F + 3.8F * 0.13157895F);
      this.motionX *= 0.10800000112652783 * 0.18518518F;
      this.motionY *= 0.016562499382998804 * 1.2075472F;
      this.motionZ *= 1.0 * 0.02F;
      this.particleMaxAge = (int)((double)20 / (Math.random() * 1.9285715F * 0.41481480748892174 + 0.34020618F * 0.587878804337114));
      this.noClip = true;
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.24358974F * 4.064210519940899;
      this.motionY *= 0.66 * 1.5;
      this.motionZ *= 1.2600000273097651 * 0.78571427F;
      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }
   }
}
