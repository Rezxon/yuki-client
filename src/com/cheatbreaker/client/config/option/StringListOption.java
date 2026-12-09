package com.cheatbreaker.client.config.option;

import java.util.List;

public class StringListOption extends StringOption {
   private List list;

   public StringListOption(String var1, String var2, String var3) {
      super(var1, var2, var3);
   }

   @Override
   public void method_179(String var1) {
      if (this.list.contains(var1)) {
         super.method_177(var1);
      }
   }

   public void method_502(List var1) {
      this.list = var1;
   }

   @Override
   public void method_177(Object var1) {
      this.method_179((String)var1);
   }
}
