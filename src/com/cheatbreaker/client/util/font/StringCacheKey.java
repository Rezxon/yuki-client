package com.cheatbreaker.client.util.font;

public class StringCacheKey {
   private String string;
   private int field_650;
   private boolean field_651;

   public StringCacheKey(String var1, int var2, boolean var3) {
      this.string = var1;
      this.field_650 = var2;
      this.field_651 = var3;
   }

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         StringCacheKey var2 = (StringCacheKey)var1;
         return this.field_650 == var2.field_650 && this.field_651 == var2.field_651 && this.string.equals(var2.string);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int var1 = this.string.hashCode();
      var1 = 31 * var1 + this.field_650;
      return 31 * var1 + (this.field_651 ? 1 : 0);
   }

   public static String method_318(StringCacheKey var0, String var1) {
      return var0.string = var1;
   }

   public static int method_317(StringCacheKey var0, int var1) {
      return var0.field_650 = var1;
   }

   public static boolean method_319(StringCacheKey var0, boolean var1) {
      return var0.field_651 = var1;
   }
}
