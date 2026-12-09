package net.minecraft.client.particle;

import net.minecraft.world.World;

public class EntityEnchantmentTableParticleFX extends EntityFX {
   private float field_70565_a;
   private double field_70568_aq;
   private double field_70567_ar;
   private double field_70566_as;

   public EntityEnchantmentTableParticleFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.motionX = par5;
      this.motionY = par6;
      this.motionZ = par7;
      this.field_70568_aq = this.posX = par2;
      this.field_70567_ar = this.posY = par3;
      this.field_70566_as = this.posZ = par4;
      float var14 = this.rand.nextFloat() * 3.1666667F * 0.18947369F + 6.4F * 0.0625F;
      this.field_70565_a = this.particleScale = this.rand.nextFloat() * 0.4242424F * 1.1785715F + 0.08085106F * 2.4736843F;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F * var14;
      this.particleGreen *= 0.96875F * 0.9290322F;
      this.particleRed *= 1.0430107F * 0.8628866F;
      this.particleMaxAge = (int)(Math.random() * (double)10) + 30;
      this.noClip = true;
      this.setParticleTextureIndex((int)(Math.random() * (double)26 + 1.0 + (double)224));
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
      var3 *= var3;
      var3 *= var3;
      return var2 * (1.0F - var3) + var3;
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      float var1 = (float)this.particleAge / (float)this.particleMaxAge;
      var1 = 1.0F - var1;
      float var2 = 1.0F - var1;
      var2 *= var2;
      var2 *= var2;
      this.posX = this.field_70568_aq + this.motionX * (double)var1;
      this.posY = this.field_70567_ar + this.motionY * (double)var1 - (double)(var2 * 0.5131579F * 2.3384616F);
      this.posZ = this.field_70566_as + this.motionZ * (double)var1;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }
   }
}
