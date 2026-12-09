package net.minecraft.client.util;

import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class JsonException extends IOException {
   private final List field_151383_a = Lists.newArrayList();
   private final String field_151382_b;

   public JsonException(String par1) {
      this.field_151383_a.add(new JsonException.Entry(null));
      this.field_151382_b = par1;
   }

   public JsonException(String par1, Throwable par2) {
      super(par2);
      this.field_151383_a.add(new JsonException.Entry(null));
      this.field_151382_b = par1;
   }

   public void func_151380_a(String par1) {
      ((JsonException.Entry)this.field_151383_a.get(0)).func_151373_a(par1);
   }

   public void func_151381_b(String par1) {
      ((JsonException.Entry)this.field_151383_a.get(0)).field_151376_a = par1;
      this.field_151383_a.add(0, new JsonException.Entry(null));
   }

   @Override
   public String getMessage() {
      return "Invalid " + ((JsonException.Entry)this.field_151383_a.get(this.field_151383_a.size() - 1)).toString() + ": " + this.field_151382_b;
   }

   public static JsonException func_151379_a(Exception par1) {
      if (par1 instanceof JsonException) {
         return (JsonException)par1;
      } else {
         String var1 = par1.getMessage();
         if (par1 instanceof FileNotFoundException) {
            var1 = "File not found";
         }

         return new JsonException(var1, par1);
      }
   }

   public static class Entry {
      private String field_151376_a = null;
      private final List field_151375_b = Lists.newArrayList();

      private Entry() {
      }

      private void func_151373_a(String par1) {
         this.field_151375_b.add(0, par1);
      }

      public String func_151372_b() {
         return StringUtils.join(this.field_151375_b, "->");
      }

      @Override
      public String toString() {
         return this.field_151376_a != null
            ? (!this.field_151375_b.isEmpty() ? this.field_151376_a + " " + this.func_151372_b() : this.field_151376_a)
            : (!this.field_151375_b.isEmpty() ? "(Unknown file) " + this.func_151372_b() : "(Unknown file)");
      }

      public Entry(Object par1) {
         this();
      }
   }
}
