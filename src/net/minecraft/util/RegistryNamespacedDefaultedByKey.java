package net.minecraft.util;

public class RegistryNamespacedDefaultedByKey extends RegistryNamespaced {
   private final String field_148760_d;
   private Object field_148761_e;

   public RegistryNamespacedDefaultedByKey(String par1) {
      this.field_148760_d = par1;
   }

   @Override
   public void addObject(int par1, String par2, Object par3) {
      if (this.field_148760_d.equals(par2)) {
         this.field_148761_e = par3;
      }

      super.addObject(par1, par2, par3);
   }

   @Override
   public Object getObject(String par1) {
      Object var2 = super.getObject(par1);
      return var2 == null ? this.field_148761_e : var2;
   }

   @Override
   public Object getObjectById(int var1) {
      Object var2 = super.getObjectById(var1);
      return var2 == null ? this.field_148761_e : var2;
   }

   @Override
   public Object getObject(Object par1) {
      return this.getObject((String)par1);
   }
}
