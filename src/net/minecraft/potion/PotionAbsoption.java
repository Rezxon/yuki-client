package net.minecraft.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;

public class PotionAbsoption extends Potion {
   public PotionAbsoption(int par1, boolean par2, int par3) {
      super(par1, par2, par3);
   }

   @Override
   public void removeAttributesModifiersFromEntity(EntityLivingBase par1, BaseAttributeMap par2, int par3) {
      par1.setAbsorptionAmount(par1.getAbsorptionAmount() - (float)(4 * (par3 + 1)));
      super.removeAttributesModifiersFromEntity(par1, par2, par3);
   }

   @Override
   public void applyAttributesModifiersToEntity(EntityLivingBase par1, BaseAttributeMap par2, int par3) {
      par1.setAbsorptionAmount(par1.getAbsorptionAmount() + (float)(4 * (par3 + 1)));
      super.applyAttributesModifiersToEntity(par1, par2, par3);
   }
}
