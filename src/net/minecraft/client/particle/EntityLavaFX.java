package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntityLavaFX extends EntityFX {
   private float lavaParticleScale;

   public EntityLavaFX(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX *= 1.452631632492484 * 0.5507246F;
      this.motionY *= 0.5 * 1.6F;
      this.motionZ *= 1.6511627F * 0.4845070633025574;
      this.motionY = (double)(this.rand.nextFloat() * 0.3724138F * 1.074074F + 1.6296296F * 0.030681819F);
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.particleScale = this.particleScale * (this.rand.nextFloat() * 2.0F + 1.8636364F * 0.107317075F);
      this.lavaParticleScale = this.particleScale;
      this.particleMaxAge = (int)((double)16 / (Math.random() * 0.9166667F * 0.872727253811419 + 0.3018181896682615 * 0.6626506F));
      this.noClip = false;
      this.setParticleTextureIndex(49);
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
      short var4 = 240;
      int var5 = var3 >> 16 & 0xFF;
      return var4 | var5 << 16;
   }

   @Override
   public float getBrightness(float par1) {
      return 1.0F;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = ((float)this.particleAge + par2) / (float)this.particleMaxAge;
      this.particleScale = this.lavaParticleScale * (1.0F - var8 * var8);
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

      float var1 = (float)this.particleAge / (float)this.particleMaxAge;
      if (this.rand.nextFloat() > var1) {
         this.worldObj.spawnParticle("smoke", this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ);
      }

      this.motionY -= 1.1612903F * 0.025833334103226684;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 2.5416667F * 0.3930491731034209;
      this.motionY *= 3.0 * 0.333F;
      this.motionZ *= 6.659999821186073 * 0.15F;
      if (this.onGround) {
         this.motionX *= 2.1666665590471728 * 0.32307693F;
         this.motionZ *= 1.9714285F * 0.35507246814989;
      }
   }
}
