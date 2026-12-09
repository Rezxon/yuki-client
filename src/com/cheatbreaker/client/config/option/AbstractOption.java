package com.cheatbreaker.client.config.option;

import com.google.gson.JsonObject;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public abstract class AbstractOption implements IOption {
   private Object object;
   private Object object2;
   private String string;
   private String string2;
   private String string3;
   private Optional optional = Optional.empty();

   public AbstractOption(String var1, String var2, Object var3) {
      this.string = var1;
      this.string2 = var2;
      this.object = this.object2 = var3;
   }

   public void method_180(Consumer var1) {
      this.optional = Optional.of(var1);
   }

   public abstract void method_179(String var1);

   public void method_177(Object var1) {
      if (!Objects.equals(this.object, var1)) {
         this.object = var1;
         this.optional.ifPresent(consumer -> AbstractOption.method_178(var1, (Consumer)consumer));
      }
   }

   public Object method_176() {
      return this.object;
   }

   @Override
   public void method_529(JsonObject var1) {
      var1.addProperty(this.string, this.object.toString());
   }

   @Override
   public void method_530(JsonObject var1) {
      this.method_179(var1.getAsString());
   }

   public void method_174() {
      this.object = this.object2;
   }

   public Object method_173() {
      return this.object;
   }

   public Object method_170() {
      return this.object2;
   }

   public String method_169() {
      return this.string;
   }

   public String method_172() {
      return this.string2;
   }

   public void method_175(String var1) {
      this.string3 = var1;
   }

   public String method_171() {
      return this.string3;
   }

   private static void method_178(Object var0, Consumer var1) {
      var1.accept(var0);
   }
}
