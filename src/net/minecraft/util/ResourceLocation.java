package net.minecraft.util;

import org.apache.commons.lang3.Validate;

public class ResourceLocation {
   private final String resourceDomain;
   private final String resourcePath;

   public ResourceLocation(String par1, String par2) {
      Validate.notNull(par2);
      if (par1 != null && par1.length() != 0) {
         this.resourceDomain = par1;
      } else {
         this.resourceDomain = "minecraft";
      }

      this.resourcePath = par2;
   }

   public ResourceLocation(String par1) {
      String var2 = "minecraft";
      String var3 = par1;
      int var4 = par1.indexOf(58);
      if (var4 >= 0) {
         var3 = par1.substring(var4 + 1, par1.length());
         if (var4 > 1) {
            var2 = par1.substring(0, var4);
         }
      }

      this.resourceDomain = var2.toLowerCase();
      this.resourcePath = var3;
   }

   public String getResourcePath() {
      return this.resourcePath;
   }

   public String getResourceDomain() {
      return this.resourceDomain;
   }

   @Override
   public String toString() {
      return this.resourceDomain + ":" + this.resourcePath;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (this == p_equals_1_) {
         return true;
      } else if (!(p_equals_1_ instanceof ResourceLocation)) {
         return false;
      } else {
         ResourceLocation var2 = (ResourceLocation)p_equals_1_;
         return this.resourceDomain.equals(var2.resourceDomain) && this.resourcePath.equals(var2.resourcePath);
      }
   }

   @Override
   public int hashCode() {
      return 31 * this.resourceDomain.hashCode() + this.resourcePath.hashCode();
   }
}
