package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntitySpellParticleFX extends EntityFX {
   private int baseSpellTextureIndex = 128;

   public EntitySpellParticleFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.motionY *= 1.1428572F * 0.17499999478459383;
      if (par5 == 0.0 && par7 == 0.0) {
         this.motionX *= 0.03260869681412649 * 3.0666666F;
         this.motionZ *= 0.003636363690549677 * 27.5;
      }

      this.particleScale *= 7.8333335F * 0.09574468F;
      this.particleMaxAge = (int)((double)8 / (Math.random() * 1.3142857702410975 * 0.6086956F + 0.00392156862745098 * 51.0));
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

      this.setParticleTextureIndex(this.baseSpellTextureIndex + (7 - this.particleAge * 8 / this.particleMaxAge));
      this.motionY += 1.28F * 0.0031250000698491947;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (this.posY == this.prevPosY) {
         this.motionX *= 0.29591838F * 3.7172412799881727;
         this.motionZ *= 0.34736842F * 3.16666668382558;
      }

      this.motionX *= 1.0 * 0.96F;
      this.motionY *= 0.9257142847289844 * 1.037037F;
      this.motionZ *= 0.8639999394893675 * 1.1111112F;
      if (this.onGround) {
         this.motionX *= 0.78350514F * 0.8934210521310898;
         this.motionZ *= 1.4F * 0.5;
      }
   }

   public void setBaseSpellTextureIndex(int par1) {
      this.baseSpellTextureIndex = par1;
   }
}
