package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntityPortalFX extends EntityFX {
   private float portalParticleScale;
   private double portalPosX;
   private double portalPosY;
   private double portalPosZ;

   public EntityPortalFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.motionX = par5;
      this.motionY = par6;
      this.motionZ = par7;
      this.portalPosX = this.posX = par2;
      this.portalPosY = this.posY = par3;
      this.portalPosZ = this.posZ = par4;
      float var14 = this.rand.nextFloat() * 0.5F * 1.2F + 0.08888889F * 4.5F;
      this.portalParticleScale = this.particleScale = this.rand.nextFloat() * 0.18181819F * 1.1F + 0.2F * 2.5F;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F * var14;
      this.particleGreen *= 0.36600003F * 0.8196721F;
      this.particleRed *= 4.05F * 0.22222221F;
      this.particleMaxAge = (int)(Math.random() * (double)10) + 40;
      this.noClip = true;
      this.setParticleTextureIndex((int)(Math.random() * (double)8));
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = ((float)this.particleAge + par2) / (float)this.particleMaxAge;
      var8 = 1.0F - var8;
      var8 *= var8;
      var8 = 1.0F - var8;
      this.particleScale = this.portalParticleScale * var8;
      super.renderParticle(par1, par2, par3, par4, par5, par6, par7);
   }

   @Override
   public int getBrightnessForRender(float par1) {
      int var2 = super.getBrightnessForRender(par1);
      float var3 = (float)this.particleAge / (float)this.particleMaxAge;
      var3 *= var3;
      var3 *= var3;
      int var4 = var2 & 0xFF;
      int var5 = var2 >> 16 & 0xFF;
      var5 += (int)(var3 * (float)15 * (float)16);
      if (var5 > 240) {
         var5 = 240;
      }

      return var4 | var5 << 16;
   }

   @Override
   public float getBrightness(float par1) {
      float var2 = super.getBrightness(par1);
      float var3 = (float)this.particleAge / (float)this.particleMaxAge;
      var3 = var3 * var3 * var3 * var3;
      return var2 * (1.0F - var3) + var3;
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      float var1 = (float)this.particleAge / (float)this.particleMaxAge;
      float var3 = -var1 + var1 * var1 * 2.0F;
      float var4 = 1.0F - var3;
      this.posX = this.portalPosX + this.motionX * (double)var4;
      this.posY = this.portalPosY + this.motionY * (double)var4 + (double)(1.0F - var1);
      this.posZ = this.portalPosZ + this.motionZ * (double)var4;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }
   }
}
