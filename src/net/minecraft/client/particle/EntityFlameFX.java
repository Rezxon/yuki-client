package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntityFlameFX extends EntityFX {
   private float flameScale;

   public EntityFlameFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.motionX = this.motionX * 8.333333147068819E-4 * 12.0 + par5;
      this.motionY = this.motionY * 0.025789473512289923 * 0.3877551F + par6;
      this.motionZ = this.motionZ * 0.0018749999022111326 * 5.3333335F + par7;
      double var14 = par2 + (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 2.0588236F * 0.024285713F);
      var14 = par3 + (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.37974682F * 0.13166668F);
      var14 = par4 + (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.10222223F * 0.48913044F);
      this.flameScale = this.particleScale;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.particleMaxAge = (int)((double)8 / (Math.random() * 14.666667F * 0.05454545336321369 + 0.64788735F * 0.30869564017411266)) + 4;
      this.noClip = true;
      this.setParticleTextureIndex(48);
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = ((float)this.particleAge + par2) / (float)this.particleMaxAge;
      this.particleScale = this.flameScale * (1.0F - var8 * var8 * 26.0F * 0.01923077F);
      super.renderParticle(par1, par2, par3, par4, par5, par6, par7);
   }

   @Override
   public int getBrightnessForRender(float par1) {
      float var2 = ((float)this.particleAge + par1) / (float)this.particleMaxAge;
      if (var2 < 0.0F) {
         var2 = 0.0F;
      }

      if (var2 > 1.0F) {
         var2 = 1.0F;
      }

      int var3 = super.getBrightnessForRender(par1);
      int var4 = var3 & 0xFF;
      int var5 = var3 >> 16 & 0xFF;
      var4 += (int)(var2 * (float)15 * (float)16);
      if (var4 > 240) {
         var4 = 240;
      }

      return var4 | var5 << 16;
   }

   @Override
   public float getBrightness(float par1) {
      float var2 = ((float)this.particleAge + par1) / (float)this.particleMaxAge;
      if (var2 < 0.0F) {
         var2 = 0.0F;
      }

      if (var2 > 1.0F) {
         var2 = 1.0F;
      }

      float var3 = super.getBrightness(par1);
      return var3 * var2 + (1.0F - var2);
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 2.8490321176927904 * 0.33695653F;
      this.motionY *= 0.13292307200177894 * 7.2222223F;
      this.motionZ *= 0.51428574F * 1.8666665198626424;
      if (this.onGround) {
         this.motionX *= 1.75 * 0.3999999931880406;
         this.motionZ *= 1.0616666158917893 * 0.6593407F;
      }
   }
}
