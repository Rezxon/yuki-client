package net.minecraft.src;

public class RangeListInt {
   private RangeInt[] ranges = new RangeInt[0];

   public void addRange(RangeInt ri) {
      this.ranges = (RangeInt[])Config.addObjectToArray(this.ranges, ri);
   }

   public boolean isInRange(int val) {
      for (int var2 = 0; var2 < this.ranges.length; var2++) {
         RangeInt var3 = this.ranges[var2];
         if (var3.isInRange(val)) {
            return true;
         }
      }

      return false;
   }

   public int getCountRanges() {
      return this.ranges.length;
   }

   public RangeInt getRange(int i) {
      return this.ranges[i];
   }

   @Override
   public String toString() {
      StringBuffer var1 = new StringBuffer();
      var1.append("[");

      for (int var2 = 0; var2 < this.ranges.length; var2++) {
         RangeInt var3 = this.ranges[var2];
         if (var2 > 0) {
            var1.append(", ");
         }

         var1.append(var3.toString());
      }

      var1.append("]");
      return var1.toString();
   }
}
