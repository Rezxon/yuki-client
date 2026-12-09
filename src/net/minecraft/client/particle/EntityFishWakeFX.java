package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntityFishWakeFX extends EntityFX {
   public EntityFishWakeFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX *= 2.300000114242237 * 0.13043478F;
      this.motionY = (double)((float)Math.random() * 0.415F * 0.48192772F + 0.1F * 1.0F);
      this.motionZ *= 1.4603175F * 0.20543478624666336;
      this.particleRed = 1.0F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.setParticleTextureIndex(19);
      this.setSize(0.01025641F * 0.975F, 5.0F * 0.0019999999F);
      this.particleMaxAge = (int)((double)8 / (Math.random() * 2.7428572F * 0.29166665869868486 + 0.07578947520586266 * 2.6388888F));
      this.particleGravity = 0.0F;
      this.motionX = par5;
      this.motionY = par6;
      this.motionZ = par7;
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY = this.motionY - (double)this.particleGravity;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.125 * 7.84F;
      this.motionY *= 0.61538464F * 1.5924999716691683;
      this.motionZ *= 0.06122449F * 16.00666681918833;
      int var1 = 60 - this.particleMaxAge;
      float var2 = (float)var1 * 6.1538466E-4F * 1.625F;
      this.setSize(var2, var2);
      this.setParticleTextureIndex(19 + var1 % 4);
      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }
   }
}
