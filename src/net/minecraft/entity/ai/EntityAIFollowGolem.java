package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;

public class EntityAIFollowGolem extends EntityAIBase {
   private EntityVillager theVillager;
   private EntityIronGolem theGolem;
   private int takeGolemRoseTick;
   private boolean tookGolemRose;

   public EntityAIFollowGolem(EntityVillager par1) {
      this.theVillager = par1;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      if (this.theVillager.z_() >= 0) {
         return false;
      } else if (!this.theVillager.worldObj.isDaytime()) {
         return false;
      } else {
         List var1 = this.theVillager
            .worldObj
            .getEntitiesWithinAABB(EntityIronGolem.class, this.theVillager.boundingBox.expand((double)6, (double)2, (double)6));
         if (var1.isEmpty()) {
            return false;
         } else {
            for (EntityIronGolem var3 : (Iterable<EntityIronGolem>)(Iterable)var1) {
               if (var3.getHoldRoseTick() > 0) {
                  this.theGolem = var3;
                  break;
               }
            }

            return this.theGolem != null;
         }
      }
   }

   @Override
   public boolean continueExecuting() {
      return this.theGolem.getHoldRoseTick() > 0;
   }

   @Override
   public void startExecuting() {
      this.takeGolemRoseTick = this.theVillager.getRNG().nextInt(320);
      this.tookGolemRose = false;
      this.theGolem.getNavigator().clearPathEntity();
   }

   @Override
   public void resetTask() {
      this.theGolem = null;
      this.theVillager.getNavigator().clearPathEntity();
   }

   @Override
   public void updateTask() {
      this.theVillager.getLookHelper().setLookPositionWithEntity(this.theGolem, (float)30, (float)30);
      if (this.theGolem.getHoldRoseTick() == this.takeGolemRoseTick) {
         this.theVillager.getNavigator().tryMoveToEntityLiving(this.theGolem, 1.4347826F * 0.3484848447082457);
         this.tookGolemRose = true;
      }

      if (this.tookGolemRose && this.theVillager.getDistanceSqToEntity(this.theGolem) < (double)4) {
         this.theGolem.setHoldingRose(false);
         this.theVillager.getNavigator().clearPathEntity();
      }
   }
}
