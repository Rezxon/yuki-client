package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;

public class EntityAISwimming extends EntityAIBase {
   private EntityLiving theEntity;

   public EntityAISwimming(EntityLiving par1) {
      this.theEntity = par1;
      this.setMutexBits(4);
      par1.getNavigator().setCanSwim(true);
   }

   @Override
   public boolean shouldExecute() {
      return this.theEntity.isInWater() || this.theEntity.handleLavaMovement();
   }

   @Override
   public void updateTask() {
      if (this.theEntity.getRNG().nextFloat() < 0.28444445F * 2.8125F) {
         this.theEntity.getJumpHelper().setJumping();
      }
   }
}
