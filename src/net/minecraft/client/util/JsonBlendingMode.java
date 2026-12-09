package net.minecraft.client.util;

import com.cheatbreaker.client.custom.HudCache;
import com.google.gson.JsonObject;
import net.minecraft.util.JsonUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public class JsonBlendingMode {
   private static JsonBlendingMode field_148118_a = null;
   private final int field_148116_b;
   private final int field_148117_c;
   private final int field_148114_d;
   private final int field_148115_e;
   private final int field_148112_f;
   private final boolean field_148113_g;
   private final boolean field_148119_h;

   private JsonBlendingMode(boolean par1, boolean par2, int par3, int par4, int par5, int par6, int par7) {
      this.field_148113_g = par1;
      this.field_148116_b = par3;
      this.field_148114_d = par4;
      this.field_148117_c = par5;
      this.field_148115_e = par6;
      this.field_148119_h = par2;
      this.field_148112_f = par7;
   }

   public JsonBlendingMode() {
      this(false, true, 1, 0, 1, 0, 32774);
   }

   public JsonBlendingMode(int par1, int par2, int par3) {
      this(false, false, par1, par2, par1, par2, par3);
   }

   public JsonBlendingMode(int par1, int par2, int par3, int par4, int par5) {
      this(true, false, par1, par2, par3, par4, par5);
   }

   public void func_148109_a() {
      if (!this.equals(field_148118_a)) {
         if (field_148118_a == null || this.field_148119_h != field_148118_a.func_148111_b()) {
            field_148118_a = this;
            if (this.field_148119_h) {
               GL11.glDisable(3042);
               return;
            }

            GL11.glEnable(3042);
         }

         GL14.glBlendEquation(this.field_148112_f);
         if (this.field_148113_g) {
            GL14.glBlendFuncSeparate(this.field_148116_b, this.field_148114_d, this.field_148117_c, this.field_148115_e);
         } else {
            HudCache.glBlendFunc(this.field_148116_b, this.field_148114_d);
         }
      }
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (this == p_equals_1_) {
         return true;
      } else if (!(p_equals_1_ instanceof JsonBlendingMode)) {
         return false;
      } else {
         JsonBlendingMode var2 = (JsonBlendingMode)p_equals_1_;
         return this.field_148112_f != var2.field_148112_f
            ? false
            : (
               this.field_148115_e != var2.field_148115_e
                  ? false
                  : (
                     this.field_148114_d != var2.field_148114_d
                        ? false
                        : (
                           this.field_148119_h != var2.field_148119_h
                              ? false
                              : (
                                 this.field_148113_g != var2.field_148113_g
                                    ? false
                                    : (this.field_148117_c != var2.field_148117_c ? false : this.field_148116_b == var2.field_148116_b)
                              )
                        )
                  )
            );
      }
   }

   @Override
   public int hashCode() {
      int var1 = this.field_148116_b;
      var1 = 31 * var1 + this.field_148117_c;
      var1 = 31 * var1 + this.field_148114_d;
      var1 = 31 * var1 + this.field_148115_e;
      var1 = 31 * var1 + this.field_148112_f;
      var1 = 31 * var1 + (this.field_148113_g ? 1 : 0);
      return 31 * var1 + (this.field_148119_h ? 1 : 0);
   }

   public boolean func_148111_b() {
      return this.field_148119_h;
   }

   public static JsonBlendingMode func_148110_a(JsonObject par1) {
      if (par1 == null) {
         return new JsonBlendingMode();
      } else {
         int var1 = 32774;
         int var2 = 1;
         int var3 = 0;
         int var4 = 1;
         int var5 = 0;
         boolean var6 = true;
         boolean var7 = false;
         if (JsonUtils.jsonObjectFieldTypeIsString(par1, "func")) {
            var1 = func_148108_a(par1.get("func").getAsString());
            if (var1 != 32774) {
               var6 = false;
            }
         }

         if (JsonUtils.jsonObjectFieldTypeIsString(par1, "srcrgb")) {
            var2 = func_148107_b(par1.get("srcrgb").getAsString());
            if (var2 != 1) {
               var6 = false;
            }
         }

         if (JsonUtils.jsonObjectFieldTypeIsString(par1, "dstrgb")) {
            var3 = func_148107_b(par1.get("dstrgb").getAsString());
            if (var3 != 0) {
               var6 = false;
            }
         }

         if (JsonUtils.jsonObjectFieldTypeIsString(par1, "srcalpha")) {
            var4 = func_148107_b(par1.get("srcalpha").getAsString());
            if (var4 != 1) {
               var6 = false;
            }

            var7 = true;
         }

         if (JsonUtils.jsonObjectFieldTypeIsString(par1, "dstalpha")) {
            var5 = func_148107_b(par1.get("dstalpha").getAsString());
            if (var5 != 0) {
               var6 = false;
            }

            var7 = true;
         }

         return var6 ? new JsonBlendingMode() : (var7 ? new JsonBlendingMode(var2, var3, var4, var5, var1) : new JsonBlendingMode(var2, var3, var1));
      }
   }

   private static int func_148108_a(String par1) {
      String var1 = par1.trim().toLowerCase();
      return var1.equals("add")
         ? 32774
         : (
            var1.equals("subtract")
               ? 32778
               : (
                  var1.equals("reversesubtract")
                     ? 32779
                     : (var1.equals("reverse_subtract") ? 32779 : (var1.equals("min") ? 32775 : (var1.equals("max") ? 32776 : 32774)))
               )
         );
   }

   private static int func_148107_b(String par1) {
      String var1 = par1.trim().toLowerCase();
      var1 = var1.replaceAll("_", "");
      var1 = var1.replaceAll("one", "1");
      var1 = var1.replaceAll("zero", "0");
      var1 = var1.replaceAll("minus", "-");
      return var1.equals("0")
         ? 0
         : (
            var1.equals("1")
               ? 1
               : (
                  var1.equals("srccolor")
                     ? 768
                     : (
                        var1.equals("1-srccolor")
                           ? 769
                           : (
                              var1.equals("dstcolor")
                                 ? 774
                                 : (
                                    var1.equals("1-dstcolor")
                                       ? 775
                                       : (
                                          var1.equals("srcalpha")
                                             ? 770
                                             : (var1.equals("1-srcalpha") ? 771 : (var1.equals("dstalpha") ? 772 : (var1.equals("1-dstalpha") ? 773 : -1)))
                                       )
                                 )
                           )
                     )
               )
         );
   }
}
