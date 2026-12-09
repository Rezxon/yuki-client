package net.minecraft.entity.ai.attributes;

import java.util.Collection;
import java.util.UUID;

public interface IAttributeInstance {
   IAttribute getAttribute();

   double getBaseValue();

   void setBaseValue(double p_111128_1_);

   Collection func_111122_c();

   AttributeModifier getModifier(UUID p_111127_1_);

   void applyModifier(AttributeModifier var1);

   void removeModifier(AttributeModifier var1);

   void removeAllModifiers();

   double getAttributeValue();
}
