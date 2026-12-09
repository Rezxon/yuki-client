package net.minecraft.entity.monster;

import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.IAnimals;

public interface IMob extends IAnimals {
   IEntitySelector b_ = new IEntitySelector() {
      @Override
      public boolean isEntityApplicable(Entity par1) {
         return par1 instanceof IMob;
      }
   };
}
