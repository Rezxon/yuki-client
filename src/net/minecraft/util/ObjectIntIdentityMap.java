package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;

public class ObjectIntIdentityMap implements IObjectIntIterable {
   private IdentityHashMap field_148749_a = new IdentityHashMap(512);
   private List field_148748_b = Lists.newArrayList();

   public void func_148746_a(Object par1, int par2) {
      this.field_148749_a.put(par1, par2);

      while (this.field_148748_b.size() <= par2) {
         this.field_148748_b.add(null);
      }

      this.field_148748_b.set(par2, par1);
   }

   public int func_148747_b(Object par1) {
      Integer var2 = (Integer)this.field_148749_a.get(par1);
      return var2 == null ? -1 : var2;
   }

   public Object func_148745_a(int par1) {
      return par1 >= 0 && par1 < this.field_148748_b.size() ? this.field_148748_b.get(par1) : null;
   }

   @Override
   public Iterator iterator() {
      return Iterators.filter(this.field_148748_b.iterator(), Predicates.notNull());
   }

   public boolean func_148744_b(int par1) {
      return this.func_148745_a(par1) != null;
   }
}
