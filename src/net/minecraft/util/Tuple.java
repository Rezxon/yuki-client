package net.minecraft.util;

public class Tuple {
   private Object first;
   private Object second;

   public Tuple(Object par1, Object par2) {
      this.first = par1;
      this.second = par2;
   }

   public Object getFirst() {
      return this.first;
   }

   public Object getSecond() {
      return this.second;
   }
}
