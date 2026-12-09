package net.minecraft.entity.ai.attributes;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.management.LowerStringMap;

public class ServersideAttributeMap extends BaseAttributeMap {
   private final Set attributeInstanceSet = Sets.newHashSet();
   public final Map descriptionToAttributeInstanceMap = new LowerStringMap();

   public ModifiableAttributeInstance getAttributeInstance(IAttribute par1) {
      return (ModifiableAttributeInstance)super.getAttributeInstance(par1);
   }

   public ModifiableAttributeInstance getAttributeInstanceByName(String par1) {
      IAttributeInstance var2 = super.getAttributeInstanceByName(par1);
      if (var2 == null) {
         var2 = (IAttributeInstance)this.descriptionToAttributeInstanceMap.get(par1);
      }

      return (ModifiableAttributeInstance)var2;
   }

   @Override
   public IAttributeInstance registerAttribute(IAttribute par1) {
      if (this.attributesByName.containsKey(par1.getAttributeUnlocalizedName())) {
         throw new IllegalArgumentException("Attribute is already registered!");
      } else {
         ModifiableAttributeInstance var2 = new ModifiableAttributeInstance(this, par1);
         this.attributesByName.put(par1.getAttributeUnlocalizedName(), var2);
         if (par1 instanceof RangedAttribute && ((RangedAttribute)par1).getDescription() != null) {
            this.descriptionToAttributeInstanceMap.put(((RangedAttribute)par1).getDescription(), var2);
         }

         this.attributes.put(par1, var2);
         return var2;
      }
   }

   @Override
   public void addAttributeInstance(ModifiableAttributeInstance par1) {
      if (par1.getAttribute().getShouldWatch()) {
         this.attributeInstanceSet.add(par1);
      }
   }

   public Set getAttributeInstanceSet() {
      return this.attributeInstanceSet;
   }

   public Collection getWatchedAttributes() {
      HashSet var1 = Sets.newHashSet();

      for (IAttributeInstance var3 : (Iterable<IAttributeInstance>)(Iterable)this.getAllAttributes()) {
         if (var3.getAttribute().getShouldWatch()) {
            var1.add(var3);
         }
      }

      return var1;
   }
}
