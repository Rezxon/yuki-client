package com.cheatbreaker.client.module.type.armourstatus;

import java.util.List;

public class ArmourStatusDamageComparable implements Comparable {
   public int percent;
   public String colorCode;

   public ArmourStatusDamageComparable(int n, String string) {
      this.percent = n;
      this.colorCode = string;
   }

   @Override
   public String toString() {
      return this.percent + ", " + this.colorCode;
   }

   public int compare(ArmourStatusDamageComparable par1) {
      if (this.percent > par1.percent) {
         return 1;
      } else {
         return this.percent < par1.percent ? -1 : 0;
      }
   }

   public static String getDamageColor(List<ArmourStatusDamageComparable> list, int percent) {
      for (ArmourStatusDamageComparable var3 : list) {
         if (percent <= var3.percent) {
            return var3.colorCode;
         }
      }

      return "f";
   }

   @Override
   public int compareTo(Object object) {
      return this.compare((ArmourStatusDamageComparable)object);
   }
}
