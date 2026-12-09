package cbloader.mixin;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.service.IGlobalPropertyService;
import org.spongepowered.asm.service.IPropertyKey;

public class CBProps implements IGlobalPropertyService {
   private static final Map<String, Object> MAP = new ConcurrentHashMap<>();

   public IPropertyKey resolveKey(String var1) {
      return new CBProps.Key(var1);
   }

   public <T> T getProperty(IPropertyKey var1) {
      return (T)MAP.get(var1.toString());
   }

   public void setProperty(IPropertyKey var1, Object var2) {
      MAP.put(var1.toString(), var2);
   }

   public <T> T getProperty(IPropertyKey var1, T var2) {
      Object var3 = MAP.get(var1.toString());
      return (T)(var3 == null ? var2 : var3);
   }

   public String getPropertyString(IPropertyKey var1, String var2) {
      Object var3 = MAP.get(var1.toString());
      return var3 == null ? var2 : var3.toString();
   }

   static final class Key implements IPropertyKey {
      final String k;

      Key(String var1) {
         this.k = var1;
      }

      @Override
      public String toString() {
         return this.k;
      }

      @Override
      public int hashCode() {
         return this.k.hashCode();
      }

      @Override
      public boolean equals(Object var1) {
         return var1 instanceof CBProps.Key && ((CBProps.Key)var1).k.equals(this.k);
      }
   }
}
