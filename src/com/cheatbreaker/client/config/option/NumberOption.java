package com.cheatbreaker.client.config.option;

public class NumberOption extends AbstractOption {
   private Number number;
   private Number number2;

   public NumberOption(String var1, String var2, Number var3) {
      super("nr_" + var1, var2, var3);
   }

   @Override
   public void method_179(String var1) {
      this.method_640(this.method_639(var1));
   }

   public void method_640(Number var1) {
      int var2 = ((Comparable)var1).compareTo(this.number);
      int var3 = ((Comparable)var1).compareTo(this.number2);
      if (var2 >= 0 && var3 <= 0) {
         super.method_177(var1);
      }
   }

   private Number method_639(String var1) {
      Double var2 = Double.parseDouble(var1);
      Class var3 = var1.getClass();
      Object var4;
      if (var3 == Integer.class) {
         var4 = var2.intValue();
      } else if (var3 == Float.class) {
         var4 = var2.floatValue();
      } else if (var3 == Long.class) {
         var4 = var2.longValue();
      } else if (var3 == Short.class) {
         var4 = var2.shortValue();
      } else {
         var4 = var2.doubleValue();
      }

      return (Number)var4;
   }

   @Override
   public void method_177(Object var1) {
      this.method_640((Number)var1);
   }
}
