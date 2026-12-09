package net.minecraft.entity.passive;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public abstract class EntityAmbientCreature extends EntityLiving implements IAnimals {
   public EntityAmbientCreature(World par1) {
      super(par1);
   }

   @Override
   public boolean allowLeashing() {
      return false;
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      return false;
   }
}
