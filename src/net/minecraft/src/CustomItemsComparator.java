package net.minecraft.src;

import java.util.Comparator;

public class CustomItemsComparator implements Comparator {
   @Override
   public int compare(Object o1, Object o2) {
      CustomItemProperties var3 = (CustomItemProperties)o1;
      CustomItemProperties var4 = (CustomItemProperties)o2;
      return var3.weight != var4.weight
         ? var4.weight - var3.weight
         : (!Config.method_399(var3.basePath, var4.basePath) ? var3.basePath.compareTo(var4.basePath) : var3.name.compareTo(var4.name));
   }
}
