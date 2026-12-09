package net.minecraft.entity;

import net.minecraft.util.MathHelper;

public class EntityBodyHelper {
   private EntityLivingBase theLiving;
   private int rotationTickCounter;
   private float prevRenderYawHead;

   public EntityBodyHelper(EntityLivingBase par1) {
      this.theLiving = par1;
   }

   public void updateRenderAngles() {
      double var1 = this.theLiving.posX - this.theLiving.prevPosX;
      double var3 = this.theLiving.posZ - this.theLiving.prevPosZ;
      if (var1 * var1 + var3 * var3 > 1.1052633029488515E-7 * 2.2619047F) {
         this.theLiving.renderYawOffset = this.theLiving.rotationYaw;
         this.theLiving.rotationYawHead = this.computeAngleWithBound(this.theLiving.renderYawOffset, this.theLiving.rotationYawHead, (float)75);
         this.prevRenderYawHead = this.theLiving.rotationYawHead;
         this.rotationTickCounter = 0;
      } else {
         float var5 = (float)75;
         if (Math.abs(this.theLiving.rotationYawHead - this.prevRenderYawHead) > (float)15) {
            this.rotationTickCounter = 0;
            this.prevRenderYawHead = this.theLiving.rotationYawHead;
         } else {
            this.rotationTickCounter++;
            boolean var6 = true;
            if (this.rotationTickCounter > 10) {
               var5 = Math.max(1.0F - (float)(this.rotationTickCounter - 10) / (float)10, 0.0F) * (float)75;
            }
         }

         this.theLiving.renderYawOffset = this.computeAngleWithBound(this.theLiving.rotationYawHead, this.theLiving.renderYawOffset, var5);
      }
   }

   private float computeAngleWithBound(float var1, float var2, float var3) {
      float var4 = MathHelper.wrapAngleTo180_float(var1 - var2);
      if (var4 < -var3) {
         var4 = -var3;
      }

      if (var4 >= var3) {
         var4 = var3;
      }

      return var1 - var4;
   }
}
