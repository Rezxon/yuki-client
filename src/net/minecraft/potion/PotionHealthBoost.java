package net.minecraft.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;

public class PotionHealthBoost extends Potion {
   public PotionHealthBoost(int par1, boolean par2, int par3) {
      super(par1, par2, par3);
   }

   @Override
   public void removeAttributesModifiersFromEntity(EntityLivingBase par1, BaseAttributeMap par2, int par3) {
      super.removeAttributesModifiersFromEntity(par1, par2, par3);
      if (par1.getHealth() > par1.getMaxHealth()) {
         par1.setHealth(par1.getMaxHealth());
      }
   }
}
