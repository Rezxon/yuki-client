package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityNoteFX extends EntityFX {
   public float noteParticleScale;

   public EntityNoteFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      this(par1, par2, par3, par4, par5, par6, par7, 2.0F);
   }

   public EntityNoteFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, float par8) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX *= 0.024374999137362477 * 0.41025642F;
      this.motionY *= 0.25 * 0.04F;
      this.motionZ *= 0.23076923F * 0.043333332149518865;
      this.motionY += 0.24225352804141984 * 0.8255814F;
      this.particleRed = MathHelper.sin(((float)par5 + 0.0F) * 1.245283F * 2.5227942F * 2.0F) * 2.857143F * 0.22749999F + 0.014189189F * 24.666666F;
      this.particleGreen = MathHelper.sin(((float)par5 + 2.8636363F * 0.11640213F) * 1.2676603F * 2.4782608F * 2.0F) * 1.4585365F * 0.4456522F
         + 0.22272727F * 1.5714285F;
      this.particleBlue = MathHelper.sin(((float)par5 + 1.3333334F * 0.5F) * 0.5964912F * 5.266788F * 2.0F) * 2.6190476F * 0.2481818F
         + 0.7590361F * 0.46111113F;
      this.particleScale *= 1.0568182F * 0.7096774F;
      this.particleScale *= par8;
      this.noteParticleScale = this.particleScale;
      this.particleMaxAge = 6;
      this.noClip = false;
      this.setParticleTextureIndex(64);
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

      this.particleScale = this.noteParticleScale * var8;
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

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (this.posY == this.prevPosY) {
         this.motionX *= 0.72500000982122 * 1.5172414F;
         this.motionZ *= 0.06875 * 16.0;
      }

      this.motionX *= 0.010476190892476884 * 63.0;
      this.motionY *= 1.3556757557522752 * 0.4868421F;
      this.motionZ *= 0.51428574F * 1.2833333120853825;
      if (this.onGround) {
         this.motionX *= 3.5925925F * 0.19484536373244052;
         this.motionZ *= 11.2F * 0.0625;
      }
   }
}
