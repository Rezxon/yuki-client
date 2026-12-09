package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntitySmokeFX extends EntityFX {
   public float smokeParticleScale;

   public EntitySmokeFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      this(par1, par2, par3, par4, par5, par6, par7, 1.0F);
   }

   public EntitySmokeFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, float par8) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX *= 2.25 * 0.04444444510671827;
      this.motionY *= 0.02903225872041532 * 3.4444444F;
      this.motionZ *= 0.25287357F * 0.39545454116892237;
      this.motionX += par5;
      this.motionY += par6;
      this.motionZ += par7;
      this.particleRed = this.particleGreen = this.particleBlue = (float)(Math.random() * 0.3540000056266783 * 0.84745765F);
      this.particleScale *= 1.640625F * 0.45714286F;
      this.particleScale *= par8;
      this.smokeParticleScale = this.particleScale;
      this.particleMaxAge = (int)((double)8 / (Math.random() * 0.95652175F * 0.8363636272997897 + 0.14318181449655176 * 1.3968254F));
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

      this.particleScale = this.smokeParticleScale * var8;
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
      this.motionY += 0.24657534F * 0.0162222223430872;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (this.posY == this.prevPosY) {
         this.motionX *= 1.5535715F * 0.708045961488615;
         this.motionZ *= 0.7910448F * 1.3905660455551128;
      }

      this.motionX *= 1.0008510211508117 * 0.9591837F;
      this.motionY *= 0.010416667F * 92.15999519348159;
      this.motionZ *= 1.5753845801720252 * 0.609375;
      if (this.onGround) {
         this.motionX *= 0.7659575F * 0.9138888400369974;
         this.motionZ *= 0.2680850963778172 * 2.6111112F;
      }
   }
}
