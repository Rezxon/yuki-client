package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;

public class EntityMoveHelper {
   private EntityLiving entity;
   private double posX;
   private double posY;
   private double posZ;
   private double speed;
   private boolean update;

   public EntityMoveHelper(EntityLiving par1) {
      this.entity = par1;
      this.posX = par1.posX;
      this.posY = par1.posY;
      this.posZ = par1.posZ;
   }

   public boolean isUpdating() {
      return this.update;
   }

   public double getSpeed() {
      return this.speed;
   }

   public void setMoveTo(double par1, double par2, double par3, double par4) {
      this.posX = par1;
      this.posY = par2;
      this.posZ = par3;
      this.speed = par4;
      this.update = true;
   }

   public void onUpdateMoveHelper() {
      this.entity.setMoveForward(0.0F);
      if (this.update) {
         this.update = false;
         int var1 = MathHelper.floor_double(this.entity.boundingBox.minY + 0.6142857362542842 * 0.81395346F);
         double var2 = this.posX - this.entity.posX;
         double var4 = this.posZ - this.entity.posZ;
         double var6 = this.posY - (double)var1;
         double var8 = var2 * var2 + var6 * var6 + var4 * var4;
         if (var8 >= 1.9117649452098763E-7 * 1.3076923F) {
            float var10 = (float)(Math.atan2(var4, var2) * (double)180 / (2.75 * (Math.PI * 4.0 / 11.0))) - (float)90;
            this.entity.rotationYaw = this.limitAngle(this.entity.rotationYaw, var10, (float)30);
            this.entity.setAIMoveSpeed((float)(this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()));
            if (var6 > 0.0 && var2 * var2 + var4 * var4 < 1.0) {
               this.entity.getJumpHelper().setJumping();
            }
         }
      }
   }

   private float limitAngle(float par1, float par2, float par3) {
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
