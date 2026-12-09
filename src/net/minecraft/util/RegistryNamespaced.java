package net.minecraft.util;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Iterator;
import java.util.Map;

public class RegistryNamespaced extends RegistrySimple implements IObjectIntIterable {
   public final ObjectIntIdentityMap underlyingIntegerMap = new ObjectIntIdentityMap();
   public final Map field_148758_b = ((BiMap)this.registryObjects).inverse();

   public void addObject(int par1, String par2, Object par3) {
      this.underlyingIntegerMap.func_148746_a(par3, par1);
      this.putObject(ensureNamespaced(par2), par3);
   }

   @Override
   public Map createUnderlyingMap() {
      return HashBiMap.create();
   }

   public Object getObject(String par1) {
      return super.getObject(ensureNamespaced(par1));
   }

   public String getNameForObject(Object par1) {
      return (String)this.field_148758_b.get(par1);
   }

   public boolean containsKey(String par1) {
      return super.containsKey(ensureNamespaced(par1));
   }

   public int getIDForObject(Object par1) {
      return this.underlyingIntegerMap.func_148747_b(par1);
   }

   public Object getObjectById(int var1) {
      return this.underlyingIntegerMap.func_148745_a(var1);
   }

   @Override
   public Iterator iterator() {
      return this.underlyingIntegerMap.iterator();
   }

   public boolean containsId(int var1) {
      return this.underlyingIntegerMap.func_148744_b(var1);
   }

   private static String ensureNamespaced(String par1) {
      return par1.indexOf(58) == -1 ? "minecraft:" + par1 : par1;
   }

   @Override
   public boolean containsKey(Object par1) {
      return this.containsKey((String)par1);
   }

   @Override
   public Object getObject(Object par1) {
      return this.getObject((String)par1);
   }
}
