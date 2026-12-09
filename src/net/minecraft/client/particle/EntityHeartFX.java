package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntityHeartFX extends EntityFX {
   public float particleScaleOverTime;

   public EntityHeartFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      this(par1, par2, par3, par4, par5, par6, par7, 2.0F);
   }

   public EntityHeartFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, float par8) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX *= 0.00716666676277916 * 1.3953488F;
      this.motionY *= 3.0416667F * 0.0032876710734910555;
      this.motionZ *= 0.00839999989235401 * 1.1904762F;
      this.motionY += 0.1642857212801372 * 0.6086956F;
      this.particleScale *= 0.28636363F * 2.6190476F;
      this.particleScale *= par8;
      this.particleScaleOverTime = this.particleScale;
      this.particleMaxAge = 16;
      this.noClip = false;
      this.setParticleTextureIndex(80);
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

      this.particleScale = this.particleScaleOverTime * var8;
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
         this.motionX *= 1.1935484F * 0.9216215800507581;
         this.motionZ *= 35.2 * 0.03125;
      }

      this.motionX *= 15.135999800682074 * 0.056818184F;
      this.motionY *= 0.884225380182314 * 0.9726027F;
      this.motionZ *= 0.382222228580051 * 2.25;
      if (this.onGround) {
         this.motionX *= 0.42835820394678725 * 1.6341463F;
         this.motionZ *= 1.8454545390261106 * 0.37931034F;
      }
   }
}
