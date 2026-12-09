package net.minecraft.entity.ai;

import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;

public class EntityAILookAtVillager extends EntityAIBase {
   private EntityIronGolem theGolem;
   private EntityVillager theVillager;
   private int lookTime;

   public EntityAILookAtVillager(EntityIronGolem par1) {
      this.theGolem = par1;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      if (!this.theGolem.worldObj.isDaytime()) {
         return false;
      } else if (this.theGolem.getRNG().nextInt(8000) != 0) {
         return false;
      } else {
         this.theVillager = (EntityVillager)this.theGolem
            .worldObj
            .findNearestEntityWithinAABB(EntityVillager.class, this.theGolem.boundingBox.expand((double)6, (double)2, (double)6), this.theGolem);
         return this.theVillager != null;
      }
   }

   @Override
   public boolean continueExecuting() {
      return this.lookTime > 0;
   }

   @Override
   public void startExecuting() {
      this.lookTime = 400;
      this.theGolem.setHoldingRose(true);
   }

   @Override
   public void resetTask() {
      this.theGolem.setHoldingRose(false);
      this.theVillager = null;
   }

   @Override
   public void updateTask() {
      this.theGolem.getLookHelper().setLookPositionWithEntity(this.theVillager, (float)30, (float)30);
      this.lookTime--;
   }
}
