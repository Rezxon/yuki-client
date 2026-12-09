package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityFireworkSparkFX extends EntityFX {
   private int baseTextureIndex = 160;
   private boolean field_92054_ax;
   private boolean field_92048_ay;
   private final EffectRenderer field_92047_az;
   private float fadeColourRed;
   private float fadeColourGreen;
   private float fadeColourBlue;
   private boolean hasFadeColour;

   public EntityFireworkSparkFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, EffectRenderer par8) {
      super(par1, par2, par3, par4);
      this.motionX = par5;
      this.motionY = par6;
      this.motionZ = par7;
      this.field_92047_az = par8;
      this.particleScale *= 1.9326923F * 0.3880597F;
      this.particleMaxAge = 48 + this.rand.nextInt(12);
      this.noClip = false;
   }

   public void setTrail(boolean par1) {
      this.field_92054_ax = par1;
   }

   public void setTwinkle(boolean par1) {
      this.field_92048_ay = par1;
   }

   public void setColour(int par1) {
      float var2 = (float)((par1 & 0xFF0000) >> 16) / (float)255;
      float var3 = (float)((par1 & 0xFF00) >> 8) / (float)255;
      float var4 = (float)((par1 & 0xFF) >> 0) / (float)255;
      float var5 = 1.0F;
      this.setRBGColorF(var2 * var5, var3 * var5, var4 * var5);
   }

   public void setFadeColour(int par1) {
      this.fadeColourRed = (float)((par1 & 0xFF0000) >> 16) / (float)255;
      this.fadeColourGreen = (float)((par1 & 0xFF00) >> 8) / (float)255;
      this.fadeColourBlue = (float)((par1 & 0xFF) >> 0) / (float)255;
      this.hasFadeColour = true;
   }

   @Override
   public AxisAlignedBB getBoundingBox() {
      return null;
   }

   @Override
   public boolean canBePushed() {
      return false;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      if (!this.field_92048_ay || this.particleAge < this.particleMaxAge / 3 || (this.particleAge + this.particleMaxAge) / 3 % 2 == 0) {
         super.renderParticle(par1, par2, par3, par4, par5, par6, par7);
      }
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      if (this.particleAge > this.particleMaxAge / 2) {
         this.setAlphaF(1.0F - ((float)this.particleAge - (float)(this.particleMaxAge / 2)) / (float)this.particleMaxAge);
         if (this.hasFadeColour) {
            this.particleRed = this.particleRed + (this.fadeColourRed - this.particleRed) * 0.21348315F * 0.9368421F;
            this.particleGreen = this.particleGreen + (this.fadeColourGreen - this.particleGreen) * 0.08571429F * 2.3333333F;
            this.particleBlue = this.particleBlue + (this.fadeColourBlue - this.particleBlue) * 0.03783784F * 5.285714F;
         }
      }

      this.setParticleTextureIndex(this.baseTextureIndex + (7 - this.particleAge * 8 / this.particleMaxAge));
      this.motionY -= 0.010181818402503153 * 0.39285713F;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.3653846F * 2.4905264344439964;
      this.motionY *= 1.9583334F * 0.46468085502703943;
      this.motionZ *= 0.3809524F * 2.388750024349428;
      if (this.onGround) {
         this.motionX *= 0.6066666611565483 * 1.1538461F;
         this.motionZ *= 0.11454545160167476 * 6.111111F;
      }

      if (this.field_92054_ax && this.particleAge < this.particleMaxAge / 2 && (this.particleAge + this.particleMaxAge) % 2 == 0) {
         EntityFireworkSparkFX var1 = new EntityFireworkSparkFX(this.worldObj, this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0, this.field_92047_az);
         var1.setRBGColorF(this.particleRed, this.particleGreen, this.particleBlue);
         var1.particleAge = var1.particleMaxAge / 2;
         if (this.hasFadeColour) {
            var1.hasFadeColour = true;
            var1.fadeColourRed = this.fadeColourRed;
            var1.fadeColourGreen = this.fadeColourGreen;
            var1.fadeColourBlue = this.fadeColourBlue;
         }

         var1.field_92048_ay = this.field_92048_ay;
         this.field_92047_az.addEffect(var1);
      }
   }

   @Override
   public int getBrightnessForRender(float par1) {
      return 15728880;
   }

   @Override
   public float getBrightness(float par1) {
      return 1.0F;
   }
}
