package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class EntityAIOcelotAttack extends EntityAIBase {
   public World theWorld;
   public EntityLiving theEntity;
   public EntityLivingBase theVictim;
   public int attackCountdown;

   public EntityAIOcelotAttack(EntityLiving par1) {
      this.theEntity = par1;
      this.theWorld = par1.worldObj;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      EntityLivingBase var1 = this.theEntity.getAttackTarget();
      if (var1 == null) {
         return false;
      } else {
         this.theVictim = var1;
         return true;
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.theVictim.isEntityAlive()
         ? false
         : (this.theEntity.getDistanceSqToEntity(this.theVictim) > (double)225 ? false : !this.theEntity.getNavigator().noPath() || this.shouldExecute());
   }

   @Override
   public void resetTask() {
      this.theVictim = null;
      this.theEntity.getNavigator().clearPathEntity();
   }

   @Override
   public void updateTask() {
      this.theEntity.getLookHelper().setLookPositionWithEntity(this.theVictim, (float)30, (float)30);
      double var1 = (double)(this.theEntity.width * 2.0F * this.theEntity.width * 2.0F);
      double var3 = this.theEntity.getDistanceSq(this.theVictim.posX, this.theVictim.boundingBox.minY, this.theVictim.posZ);
      double var5 = 2.1860466F * 0.36595743195726793;
      if (var3 > var1 && var3 < (double)16) {
         var5 = 1.6190476F * 0.8214705767144795;
      } else if (var3 < (double)225) {
         var5 = 1.7538461216808077 * 0.34210527F;
      }

      this.theEntity.getNavigator().tryMoveToEntityLiving(this.theVictim, var5);
      this.attackCountdown = Math.max(this.attackCountdown - 1, 0);
      if (var3 <= var1 && this.attackCountdown <= 0) {
         this.attackCountdown = 20;
         this.theEntity.attackEntityAsMob(this.theVictim);
      }
   }
}
