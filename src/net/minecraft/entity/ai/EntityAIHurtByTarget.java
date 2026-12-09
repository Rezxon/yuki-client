package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.AxisAlignedBB;

public class EntityAIHurtByTarget extends EntityAITarget {
   public boolean entityCallsForHelp;
   private int revengeTimerOld;

   public EntityAIHurtByTarget(EntityCreature par1, boolean par2) {
      super(par1, false);
      this.entityCallsForHelp = par2;
      this.setMutexBits(1);
   }

   @Override
   public boolean shouldExecute() {
      int var1 = this.taskOwner.getRevengeTimer();
      return var1 != this.revengeTimerOld && this.isSuitableTarget(this.taskOwner.getAITarget(), false);
   }

   @Override
   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.taskOwner.getAITarget());
      this.revengeTimerOld = this.taskOwner.getRevengeTimer();
      if (this.entityCallsForHelp) {
         double var1 = this.getTargetDistance();

         for (EntityCreature var5 : (Iterable<EntityCreature>)(Iterable)this.taskOwner
            .worldObj
            .getEntitiesWithinAABB(
               this.taskOwner.getClass(),
               AxisAlignedBB.getBoundingBox(
                     this.taskOwner.posX,
                     this.taskOwner.posY,
                     this.taskOwner.posZ,
                     this.taskOwner.posX + 1.0,
                     this.taskOwner.posY + 1.0,
                     this.taskOwner.posZ + 1.0
                  )
                  .expand(var1, (double)10, var1)
            )) {
            if (this.taskOwner != var5 && var5.getAttackTarget() == null && !var5.isOnSameTeam(this.taskOwner.getAITarget())) {
               var5.setAttackTarget(this.taskOwner.getAITarget());
            }
         }
      }

      super.startExecuting();
   }
}
