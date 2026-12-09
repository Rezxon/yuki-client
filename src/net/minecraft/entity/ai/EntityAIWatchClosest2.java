package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;

public class EntityAIWatchClosest2 extends EntityAIWatchClosest {
   public EntityAIWatchClosest2(EntityLiving par1, Class par2, float par3, float par4) {
      super(par1, par2, par3, par4);
      this.setMutexBits(3);
   }
}
