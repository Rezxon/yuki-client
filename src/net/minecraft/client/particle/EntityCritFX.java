package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntityCritFX extends EntityFX {
   public float initialParticleScale;

   public EntityCritFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      this(par1, par2, par3, par4, par5, par6, par7, 1.0F);
   }

   public EntityCritFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, float par8) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX *= 0.09374999650754053 * 1.0666667F;
      this.motionY *= 1.1617647F * 0.08607594805198536;
      this.motionZ *= 0.27058825F * 0.36956520422250944;
      this.motionX += par5 * 0.01904761904761905 * 21.0;
      this.motionY += par6 * 1.0266666921642098 * 0.38961038F;
      this.motionZ += par7 * 0.8947368F * 0.4470588313667009;
      this.particleRed = this.particleGreen = this.particleBlue = (float)(Math.random() * 0.9714286F * 0.3088235411419175 + 0.35333334830955226 * 1.6981132F);
      this.particleScale *= 0.6818182F * 1.1F;
      this.particleScale *= par8;
      this.initialParticleScale = this.particleScale;
      this.particleMaxAge = (int)((double)6 / (Math.random() * 0.4476190412666253 * 1.7872341F + 0.4351648363049602 * 1.3787879F));
      this.particleMaxAge = (int)((float)this.particleMaxAge * par8);
      this.noClip = false;
      this.setParticleTextureIndex(65);
      this.x_();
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

      this.particleScale = this.initialParticleScale * var8;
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
      this.particleGreen = (float)((double)this.particleGreen * 0.41600000330607095 * 2.3076923F);
      this.particleBlue = (float)((double)this.particleBlue * 0.7448275617130029 * 1.2083334F);
      this.motionX *= 0.4516129F * 1.5500000197972577;
      this.motionY *= 0.42168674828577396 * 1.66F;
      this.motionZ *= 1.054054F * 0.6641025730922459;
      this.motionY -= 1.0625 * 0.018823528991026038;
      if (this.onGround) {
         this.motionX *= 3.0 * 0.23333332935969034;
         this.motionZ *= 0.52F * 1.3461538726056126;
      }
   }
}
