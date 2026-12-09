package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntitySnowShovelFX extends EntityFX {
   public float snowDigParticleScale;

   public EntitySnowShovelFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      this(par1, par2, par3, par4, par5, par6, par7, 1.0F);
   }

   public EntitySnowShovelFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, float par8) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.motionX *= 0.9605263F * 0.10410959365265449;
      this.motionY *= 0.11698113118744952 * 0.8548387F;
      this.motionZ *= 0.90425533F * 0.11058823554614836;
      this.motionX += par5;
      this.motionY += par6;
      this.motionZ += par7;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F - (float)(Math.random() * 26.40000026226043 * 0.011363637F);
      this.particleScale *= 1.0F * 0.75F;
      this.particleScale *= par8;
      this.snowDigParticleScale = this.particleScale;
      this.particleMaxAge = (int)((double)8 / (Math.random() * 0.7545454402354141 * 1.060241F + 0.23703703703703705 * 0.84375));
      this.particleMaxAge = (int)((float)this.particleMaxAge * par8);
      this.noClip = false;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = ((float)this.particleAge + par2) / (float)this.particleMaxAge * (float)32;
      if (var8 < 0.0F) {
         var8 = 0.0F;
      }

      if (var8 > 1.0F) {
         var8 = 1.0F;
      }

      this.particleScale = this.snowDigParticleScale * var8;
      super.renderParticle(par1, par2, par3, par4, par5, par6, par7);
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
      this.motionY -= 0.0038181817850790733 * 7.857143F;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.6929999901533129 * 1.4285715F;
      this.motionY *= 0.2857143F * 3.464999878481036;
      this.motionZ *= 0.9587629F * 1.0325806577553818;
      if (this.onGround) {
         this.motionX *= 0.3024691253096535 * 2.3142858F;
         this.motionZ *= 0.6774193641422446 * 1.0333333F;
      }
   }
}
