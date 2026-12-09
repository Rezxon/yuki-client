package net.minecraft.entity.ai;

import net.minecraft.entity.passive.EntityTameable;

public class EntityAITargetNonTamed extends EntityAINearestAttackableTarget {
   private EntityTameable theTameable;

   public EntityAITargetNonTamed(EntityTameable par1, Class par2, int par3, boolean par4) {
      super(par1, par2, par3, par4);
      this.theTameable = par1;
   }

   @Override
   public boolean shouldExecute() {
      return !this.theTameable.isTamed() && super.shouldExecute();
   }
}
