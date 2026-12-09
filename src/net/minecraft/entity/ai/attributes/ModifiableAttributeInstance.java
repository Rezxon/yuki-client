package net.minecraft.entity.ai.attributes;

import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ModifiableAttributeInstance implements IAttributeInstance {
   private final BaseAttributeMap attributeMap;
   private final IAttribute genericAttribute;
   private final Map mapByOperation = Maps.newHashMap();
   private final Map mapByName = Maps.newHashMap();
   private final Map mapByUUID = Maps.newHashMap();
   private double baseValue;
   private boolean needsUpdate = true;
   private double cachedValue;

   public ModifiableAttributeInstance(BaseAttributeMap par1, IAttribute par2) {
      this.attributeMap = par1;
      this.genericAttribute = par2;
      this.baseValue = par2.getDefaultValue();

      for (int var3 = 0; var3 < 3; var3++) {
         this.mapByOperation.put(var3, new HashSet());
      }
   }

   @Override
   public IAttribute getAttribute() {
      return this.genericAttribute;
   }

   @Override
   public double getBaseValue() {
      return this.baseValue;
   }

   @Override
   public void setBaseValue(double par1) {
      if (par1 != this.getBaseValue()) {
         this.baseValue = par1;
         this.flagForUpdate();
      }
   }

   public Collection getModifiersByOperation(int par1) {
      return (Collection)this.mapByOperation.get(par1);
   }

   @Override
   public Collection func_111122_c() {
      HashSet var1 = new HashSet();

      for (int var2 = 0; var2 < 3; var2++) {
         var1.addAll(this.getModifiersByOperation(var2));
      }

      return var1;
   }

   @Override
   public AttributeModifier getModifier(UUID par1) {
      return (AttributeModifier)this.mapByUUID.get(par1);
   }

   @Override
   public void applyModifier(AttributeModifier par1) {
      if (this.getModifier(par1.getID()) != null) {
         throw new IllegalArgumentException("Modifier is already applied on this attribute!");
      } else {
         Object var2 = (Set)this.mapByName.get(par1.getName());
         if (var2 == null) {
            var2 = new HashSet();
            this.mapByName.put(par1.getName(), var2);
         }

         ((Set)this.mapByOperation.get(par1.getOperation())).add(par1);
         ((Set)var2).add(par1);
         this.mapByUUID.put(par1.getID(), par1);
         this.flagForUpdate();
      }
   }

   private void flagForUpdate() {
      this.needsUpdate = true;
      this.attributeMap.addAttributeInstance(this);
   }

   @Override
   public void removeModifier(AttributeModifier par1) {
      for (int var2 = 0; var2 < 3; var2++) {
         Set var3 = (Set)this.mapByOperation.get(var2);
         var3.remove(par1);
      }

      Set var4 = (Set)this.mapByName.get(par1.getName());
      if (var4 != null) {
         var4.remove(par1);
         if (var4.isEmpty()) {
            this.mapByName.remove(par1.getName());
         }
      }

      this.mapByUUID.remove(par1.getID());
      this.flagForUpdate();
   }

   @Override
   public void removeAllModifiers() {
      Collection var1 = this.func_111122_c();
      if (var1 != null) {
         for (AttributeModifier var4 : (Iterable<AttributeModifier>)(Iterable)new ArrayList(var1)) {
            this.removeModifier(var4);
         }
      }
   }

   @Override
   public double getAttributeValue() {
      if (this.needsUpdate) {
         this.cachedValue = this.computeValue();
         this.needsUpdate = false;
      }

      return this.cachedValue;
   }

   private double computeValue() {
      double var1 = this.getBaseValue();

      for (AttributeModifier var3 : (Iterable<AttributeModifier>)(Iterable)this.getModifiersByOperation(0)) {
         var1 += var3.getAmount();
      }

      double var8 = var1;

      for (AttributeModifier var7 : (Iterable<AttributeModifier>)(Iterable)this.getModifiersByOperation(1)) {
         var8 += var1 * var7.getAmount();
      }

      for (AttributeModifier var10 : (Iterable<AttributeModifier>)(Iterable)this.getModifiersByOperation(2)) {
         var8 *= 1.0 + var10.getAmount();
      }

      return this.genericAttribute.clampValue(var8);
   }
}
