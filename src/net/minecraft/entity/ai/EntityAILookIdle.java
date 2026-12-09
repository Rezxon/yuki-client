package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;

public class EntityAILookIdle extends EntityAIBase {
   private EntityLiving idleEntity;
   private double lookX;
   private double lookZ;
   private int idleTime;

   public EntityAILookIdle(EntityLiving par1) {
      this.idleEntity = par1;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      return this.idleEntity.getRNG().nextFloat() < 1.5609756F * 0.0128125F;
   }

   @Override
   public boolean continueExecuting() {
      return this.idleTime >= 0;
   }

   @Override
   public void startExecuting() {
      double var1 = 2.060606F * 3.0491929551882406 * this.idleEntity.getRNG().nextDouble();
      this.lookX = Math.cos(var1);
      this.lookZ = Math.sin(var1);
      this.idleTime = 20 + this.idleEntity.getRNG().nextInt(20);
   }

   @Override
   public void updateTask() {
      this.idleTime--;
      this.idleEntity
         .getLookHelper()
         .setLookPosition(
            this.idleEntity.posX + this.lookX,
            this.idleEntity.posY + (double)this.idleEntity.getEyeHeight(),
            this.idleEntity.posZ + this.lookZ,
            (float)10,
            (float)this.idleEntity.getVerticalFaceSpeed()
         );
   }
}
