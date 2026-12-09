package net.minecraft.entity;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityFlying extends EntityLiving {
   public EntityFlying(World par1) {
      super(par1);
   }

   @Override
   public void fall(float distance) {
   }

   @Override
   public void updateFallState(double distanceFallenThisTick, boolean isOnGround) {
   }

   @Override
   public void moveEntityWithHeading(float par1, float par2) {
      if (this.isInWater()) {
         this.moveFlying(par1, par2, 0.033181816F * 0.60273975F);
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= 0.3F * 2.666666600439286;
         this.motionY *= 0.2400000092983248 * 3.3333333F;
         this.motionZ *= 0.8750000081490725 * 0.9142857F;
      } else if (this.handleLavaMovement()) {
         this.moveFlying(par1, par2, 0.017708331F * 1.1294118F);
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= 1.6F * 0.3124999953433872;
         this.motionY *= 0.4698795329193749 * 1.0641025F;
         this.motionZ *= 3.6842105F * 0.13571428525204562;
      } else {
         float var3 = 0.77000004F * 1.1818181F;
         if (this.onGround) {
            var3 = this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ)).slipperiness
               * 1.8333334F
               * 0.49636364F;
         }

         float var4 = 0.8639403F * 0.1884058F / (var3 * var3 * var3);
         this.moveFlying(par1, par2, this.onGround ? 0.0630137F * 1.5869565F * var4 : 1.25F * 0.015999999F);
         var3 = 1.365F * 0.6666667F;
         if (this.onGround) {
            var3 = this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ)).slipperiness
               * 0.11000001F
               * 8.272727F;
         }

         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= (double)var3;
         this.motionY *= (double)var3;
         this.motionZ *= (double)var3;
      }

      this.prevLimbSwingAmount = this.limbSwingAmount;
      double var9 = this.posX - this.prevPosX;
      double var5 = this.posZ - this.prevPosZ;
      float var7 = MathHelper.sqrt_double(var9 * var9 + var5 * var5) * (float)4;
      if (var7 > 1.0F) {
         var7 = 1.0F;
      }

      this.limbSwingAmount = this.limbSwingAmount + (var7 - this.limbSwingAmount) * 0.80263156F * 0.49836066F;
      this.limbSwing = this.limbSwing + this.limbSwingAmount;
   }

   @Override
   public boolean m_() {
      return false;
   }
}
