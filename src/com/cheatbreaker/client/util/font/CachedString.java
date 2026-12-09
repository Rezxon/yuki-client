package com.cheatbreaker.client.util.font;

import java.util.List;

public class CachedString {
   private final List list;
   private final float field_797;
   private long field_798;
   private final boolean field_799;

   public CachedString(List var1, float var2, long var3, boolean var5) {
      this.list = var1;
      this.field_797 = var2;
      this.field_798 = var3;
      this.field_799 = var5;
   }

   public void method_508() {
      for (GlyphPage var2 : (Iterable<GlyphPage>)(Iterable)this.list) {
         var2.method_290();
      }
   }

   public void method_507() {
      for (GlyphPage var2 : (Iterable<GlyphPage>)(Iterable)this.list) {
         var2.method_289();
      }
   }

   public float method_506() {
      return this.field_797;
   }

   public long method_505() {
      return this.field_798;
   }

   public void method_509(long var1) {
      this.field_798 = var1;
   }

   public boolean method_504() {
      return this.field_799;
   }
}
