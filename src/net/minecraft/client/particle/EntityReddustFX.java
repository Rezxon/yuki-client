package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntityReddustFX extends EntityFX {
   public float reddustParticleScale;

   public EntityReddustFX(World par1, double par2, double par3, double par4, float par5, float par6, float par7) {
      this(par1, par2, par3, par4, 1.0F, par5, par6, par7);
   }

   public EntityReddustFX(World par1, double par2, double par3, double par4, float par5, float par6, float par7, float par8) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX *= 0.008510638424690733 * 11.75;
      this.motionY *= 0.0827160543890613 * 1.2089552F;
      this.motionZ *= 0.23499999859929088 * 0.42553192F;
      if (par6 == 0.0F) {
         par6 = 1.0F;
      }

      float var12 = (float)Math.random() * 0.32142857F * 1.2444445F + 5.25F * 0.11428572F;
      this.particleRed = ((float)(Math.random() * 0.29714285954650566 * 0.6730769F) + 2.5411766F * 0.3148148F) * par6 * var12;
      this.particleGreen = ((float)(Math.random() * 0.20363636490530218 * 0.98214287F) + 0.078431375F * 10.2F) * par7 * var12;
      this.particleBlue = ((float)(Math.random() * 0.43571430240966874 * 0.45901638F) + 0.31764707F * 2.5185184F) * par8 * var12;
      this.particleScale *= 0.08974359F * 8.357142F;
      this.particleScale *= par5;
      this.reddustParticleScale = this.particleScale;
      this.particleMaxAge = (int)((double)8 / (Math.random() * 0.6634146572932264 * 1.2058823F + 0.7446808F * 0.2685714390910406));
      this.particleMaxAge = (int)((float)this.particleMaxAge * par5);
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

      this.particleScale = this.reddustParticleScale * var8;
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
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (this.posY == this.prevPosY) {
         this.motionX *= 0.2962963F * 3.71249997233972;
         this.motionZ *= 0.16176470134497528 * 6.8F;
      }

      this.motionX *= 0.7999999503294647 * 1.2F;
      this.motionY *= 0.6889411572066971 * 1.3934426F;
      this.motionZ *= 0.4992000031242371 * 1.9230769F;
      if (this.onGround) {
         this.motionX *= 0.44444445F * 1.5749999614432457;
         this.motionZ *= 0.5280899F * 1.3255319091301256;
      }
   }
}
