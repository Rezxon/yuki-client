package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class EntityAILeapAtTarget extends EntityAIBase {
   public EntityLiving leaper;
   public EntityLivingBase leapTarget;
   public float leapMotionY;

   public EntityAILeapAtTarget(EntityLiving par1, float par2) {
      this.leaper = par1;
      this.leapMotionY = par2;
      this.setMutexBits(5);
   }

   @Override
   public boolean shouldExecute() {
      this.leapTarget = this.leaper.getAttackTarget();
      if (this.leapTarget == null) {
         return false;
      } else {
         double var1 = this.leaper.getDistanceSqToEntity(this.leapTarget);
         return !(var1 >= (double)4) || !(var1 <= (double)16) ? false : (!this.leaper.onGround ? false : this.leaper.getRNG().nextInt(5) == 0);
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.leaper.onGround;
   }

   @Override
   public void startExecuting() {
      double var1 = this.leapTarget.posX - this.leaper.posX;
      double var3 = this.leapTarget.posZ - this.leaper.posZ;
      float var5 = MathHelper.sqrt_double(var1 * var1 + var3 * var3);
      this.leaper.motionX = this.leaper.motionX
         + var1 / (double)var5 * 0.44444445F * 1.1249999916180968 * 6.030769486540175 * 0.13265306F
         + this.leaper.motionX * 0.1692307795116892 * 1.1818181F;
      this.leaper.motionZ = this.leaper.motionZ
         + var3 / (double)var5 * 0.08108108F * 6.1666669423381615 * 0.7466667015287622 * 1.0714285F
         + this.leaper.motionZ * 4.1764708F * 0.04788732272756646;
      this.leaper.motionY = (double)this.leapMotionY;
   }
}
