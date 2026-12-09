package net.minecraft.entity.ai.attributes;

import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.server.management.LowerStringMap;

public abstract class BaseAttributeMap {
   public final Map attributes = new HashMap();
   public final Map attributesByName = new LowerStringMap();

   public IAttributeInstance getAttributeInstance(IAttribute par1) {
      return (IAttributeInstance)this.attributes.get(par1);
   }

   public IAttributeInstance getAttributeInstanceByName(String par1) {
      return (IAttributeInstance)this.attributesByName.get(par1);
   }

   public abstract IAttributeInstance registerAttribute(IAttribute p_111150_1_);

   public Collection getAllAttributes() {
      return this.attributesByName.values();
   }

   public void addAttributeInstance(ModifiableAttributeInstance par1) {
   }

   public void removeAttributeModifiers(Multimap par1) {
      for (Entry var3 : (Iterable<Entry>)(Iterable)par1.entries()) {
         IAttributeInstance var4 = this.getAttributeInstanceByName((String)var3.getKey());
         if (var4 != null) {
            var4.removeModifier((AttributeModifier)var3.getValue());
         }
      }
   }

   public void applyAttributeModifiers(Multimap par1) {
      for (Entry var3 : (Iterable<Entry>)(Iterable)par1.entries()) {
         IAttributeInstance var4 = this.getAttributeInstanceByName((String)var3.getKey());
         if (var4 != null) {
            var4.removeModifier((AttributeModifier)var3.getValue());
            var4.applyModifier((AttributeModifier)var3.getValue());
         }
      }
   }
}
