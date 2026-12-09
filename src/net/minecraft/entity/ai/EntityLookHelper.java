package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class EntityLookHelper {
   private EntityLiving entity;
   private float deltaLookYaw;
   private float deltaLookPitch;
   private boolean isLooking;
   private double posX;
   private double posY;
   private double posZ;

   public EntityLookHelper(EntityLiving par1) {
      this.entity = par1;
   }

   public void setLookPositionWithEntity(Entity par1, float par2, float par3) {
      this.posX = par1.posX;
      if (par1 instanceof EntityLivingBase) {
         this.posY = par1.posY + (double)par1.getEyeHeight();
      } else {
         this.posY = (par1.boundingBox.minY + par1.boundingBox.maxY) / (double)2;
      }

      this.posZ = par1.posZ;
      this.deltaLookYaw = par2;
      this.deltaLookPitch = par3;
      this.isLooking = true;
   }

   public void setLookPosition(double par1, double par2, double par3, float par4, float par5) {
      this.posX = par1;
      this.posY = par2;
      this.posZ = par3;
      this.deltaLookYaw = par4;
      this.deltaLookPitch = par5;
      this.isLooking = true;
   }

   public void onUpdateLook() {
      this.entity.rotationPitch = 0.0F;
      if (this.isLooking) {
         this.isLooking = false;
         double var1 = this.posX - this.entity.posX;
         double var3 = this.posY - (this.entity.posY + (double)this.entity.getEyeHeight());
         double var5 = this.posZ - this.entity.posZ;
         double var7 = (double)MathHelper.sqrt_double(var1 * var1 + var5 * var5);
         float var9 = (float)(Math.atan2(var5, var1) * (double)180 / (0.027027028F * 116.23892536816803)) - (float)90;
         float var10 = (float)(-(Math.atan2(var3, var7) * (double)180 / (0.64444447F * 4.8748849918099335)));
         this.entity.rotationPitch = this.updateRotation(this.entity.rotationPitch, var10, this.deltaLookPitch);
         this.entity.rotationYawHead = this.updateRotation(this.entity.rotationYawHead, var9, this.deltaLookYaw);
      } else {
         this.entity.rotationYawHead = this.updateRotation(this.entity.rotationYawHead, this.entity.renderYawOffset, (float)10);
      }

      float var11 = MathHelper.wrapAngleTo180_float(this.entity.rotationYawHead - this.entity.renderYawOffset);
      if (!this.entity.getNavigator().noPath()) {
         if (var11 < (float)-75) {
            this.entity.rotationYawHead = this.entity.renderYawOffset - (float)75;
         }

         if (var11 > (float)75) {
            this.entity.rotationYawHead = this.entity.renderYawOffset + (float)75;
         }
      }
   }

   private float updateRotation(float par1, float par2, float par3) {
      float var4 = MathHelper.wrapAngleTo180_float(par2 - par1);
      if (var4 > par3) {
         var4 = par3;
      }

      if (var4 < -par3) {
         var4 = -par3;
      }

      return par1 + var4;
   }
}
