package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;

public class EntityAIWatchClosest extends EntityAIBase {
   private EntityLiving theWatcher;
   public Entity closestEntity;
   private float maxDistanceForPlayer;
   private int lookTime;
   private float field_75331_e;
   private Class watchedClass;

   public EntityAIWatchClosest(EntityLiving par1, Class par2, float par3) {
      this.theWatcher = par1;
      this.watchedClass = par2;
      this.maxDistanceForPlayer = par3;
      this.field_75331_e = 1.2857143F * 0.015555555F;
      this.setMutexBits(2);
   }

   public EntityAIWatchClosest(EntityLiving par1, Class par2, float par3, float par4) {
      this.theWatcher = par1;
      this.watchedClass = par2;
      this.maxDistanceForPlayer = par3;
      this.field_75331_e = par4;
      this.setMutexBits(2);
   }

   @Override
   public boolean shouldExecute() {
      if (this.theWatcher.getRNG().nextFloat() >= this.field_75331_e) {
         return false;
      } else {
         if (this.theWatcher.getAttackTarget() != null) {
            this.closestEntity = this.theWatcher.getAttackTarget();
         }

         if (this.watchedClass == EntityPlayer.class) {
            this.closestEntity = this.theWatcher.worldObj.getClosestPlayerToEntity(this.theWatcher, (double)this.maxDistanceForPlayer);
         } else {
            this.closestEntity = this.theWatcher
               .worldObj
               .findNearestEntityWithinAABB(
                  this.watchedClass,
                  this.theWatcher.boundingBox.expand((double)this.maxDistanceForPlayer, (double)3, (double)this.maxDistanceForPlayer),
                  this.theWatcher
               );
         }

         return this.closestEntity != null;
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.closestEntity.isEntityAlive()
         ? false
         : (
            this.theWatcher.getDistanceSqToEntity(this.closestEntity) > (double)(this.maxDistanceForPlayer * this.maxDistanceForPlayer)
               ? false
               : this.lookTime > 0
         );
   }

   @Override
   public void startExecuting() {
      this.lookTime = 40 + this.theWatcher.getRNG().nextInt(40);
   }

   @Override
   public void resetTask() {
      this.closestEntity = null;
   }

   @Override
   public void updateTask() {
      this.theWatcher
         .getLookHelper()
         .setLookPosition(
            this.closestEntity.posX,
            this.closestEntity.posY + (double)this.closestEntity.getEyeHeight(),
            this.closestEntity.posZ,
            (float)10,
            (float)this.theWatcher.getVerticalFaceSpeed()
         );
      this.lookTime--;
   }
}
