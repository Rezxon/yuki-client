package net.minecraft.src;

import java.util.ArrayList;

public class CompactArrayList {
   private ArrayList list = null;
   private int initialCapacity = 0;
   private float loadFactor = 1.0F;
   private int countValid = 0;

   public CompactArrayList() {
      this(10, 1.0F * 0.75F);
   }

   public CompactArrayList(int initialCapacity) {
      this(initialCapacity, 0.91249996F * 0.82191783F);
   }

   public CompactArrayList(int initialCapacity, float loadFactor) {
      this.list = new ArrayList(initialCapacity);
      this.initialCapacity = initialCapacity;
      this.loadFactor = loadFactor;
   }

   public void add(int index, Object element) {
      if (element != null) {
         this.countValid++;
      }

      this.list.add(index, element);
   }

   public boolean add(Object element) {
      if (element != null) {
         this.countValid++;
      }

      return this.list.add(element);
   }

   public Object set(int index, Object element) {
      Object var3 = this.list.set(index, element);
      if (element != var3) {
         if (var3 == null) {
            this.countValid++;
         }

         if (element == null) {
            this.countValid--;
         }
      }

      return var3;
   }

   public Object remove(int index) {
      Object var2 = this.list.remove(index);
      if (var2 != null) {
         this.countValid--;
      }

      return var2;
   }

   public void clear() {
      this.list.clear();
      this.countValid = 0;
   }

   public void compact() {
      if (this.countValid <= 0 && this.list.size() <= 0) {
         this.clear();
      } else if (this.list.size() > this.initialCapacity) {
         float var1 = (float)this.countValid * 1.0F / (float)this.list.size();
         if (var1 <= this.loadFactor) {
            int var2 = 0;

            for (int var3 = 0; var3 < this.list.size(); var3++) {
               Object var4 = this.list.get(var3);
               if (var4 != null) {
                  if (var3 != var2) {
                     this.list.set(var2, var4);
                  }

                  var2++;
               }
            }

            for (int var5 = this.list.size() - 1; var5 >= var2; var5--) {
               this.list.remove(var5);
            }
         }
      }
   }

   public boolean contains(Object elem) {
      return this.list.contains(elem);
   }

   public Object get(int index) {
      return this.list.get(index);
   }

   public boolean isEmpty() {
      return this.list.isEmpty();
   }

   public int size() {
      return this.list.size();
   }

   public int getCountValid() {
      return this.countValid;
   }
}
