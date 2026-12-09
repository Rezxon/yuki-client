package net.minecraft.util;

public class RegistryDefaulted extends RegistrySimple {
   private final Object defaultObject;

   public RegistryDefaulted(Object par1) {
      this.defaultObject = par1;
   }

   @Override
   public Object getObject(Object par1) {
      Object var2 = super.getObject(par1);
      return var2 == null ? this.defaultObject : var2;
   }
}
