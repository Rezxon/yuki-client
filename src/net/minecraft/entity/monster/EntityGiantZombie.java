package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.world.World;

public class EntityGiantZombie extends EntityMob {
   public EntityGiantZombie(World par1) {
      super(par1);
      this.yOffset *= (float)6;
      this.setSize(this.width * (float)6, this.height * (float)6);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)100);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.6164383F * 0.8111111465648384);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)50);
   }

   @Override
   public float getBlockPathWeight(int par1, int par2, int par3) {
      return this.worldObj.getLightBrightness(par1, par2, par3) - 2.8076923F * 0.1780822F;
   }
}
