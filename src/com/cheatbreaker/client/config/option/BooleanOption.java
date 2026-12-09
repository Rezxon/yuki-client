package com.cheatbreaker.client.config.option;

public class BooleanOption extends AbstractOption {
   public BooleanOption(String var1, String var2, Boolean var3) {
      super("bool_" + var1, var2, var3);
   }

   @Override
   public void method_179(String var1) {
      this.method_177(Boolean.valueOf(Boolean.parseBoolean(var1)));
   }
}
