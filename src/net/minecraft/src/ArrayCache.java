package net.minecraft.src;

import java.lang.reflect.Array;
import java.util.ArrayDeque;

public class ArrayCache {
   private Class elementClass = null;
   private int maxCacheSize = 0;
   private ArrayDeque cache = new ArrayDeque();

   public ArrayCache(Class elementClass, int maxCacheSize) {
      this.elementClass = elementClass;
      this.maxCacheSize = maxCacheSize;
   }

   public synchronized Object allocate(int size) {
      Object var2 = this.cache.pollLast();
      if (var2 == null || Array.getLength(var2) < size) {
         var2 = Array.newInstance(this.elementClass, size);
      }

      return var2;
   }

   public synchronized void free(Object arr) {
      if (arr != null) {
         Class var2 = arr.getClass();
         if (var2.getComponentType() != this.elementClass) {
            throw new IllegalArgumentException("Wrong component type");
         }

         if (this.cache.size() < this.maxCacheSize) {
            this.cache.add(arr);
         }
      }
   }
}
