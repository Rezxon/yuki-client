package net.minecraft.client.resources;

public class Language implements Comparable {
   private final String languageCode;
   private final String region;
   private final String name;
   private final boolean bidirectional;

   public Language(String par1, String par2, String par3, boolean par4) {
      this.languageCode = par1;
      this.region = par2;
      this.name = par3;
      this.bidirectional = par4;
   }

   public String getLanguageCode() {
      return this.languageCode;
   }

   public boolean isBidirectional() {
      return this.bidirectional;
   }

   @Override
   public String toString() {
      return String.format("%s (%s)", this.name, this.region);
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      return this == p_equals_1_ ? true : (!(p_equals_1_ instanceof Language) ? false : this.languageCode.equals(((Language)p_equals_1_).languageCode));
   }

   @Override
   public int hashCode() {
      return this.languageCode.hashCode();
   }

   public int compareTo(Language p_compareTo_1_) {
      return this.languageCode.compareTo(p_compareTo_1_.languageCode);
   }

   @Override
   public int compareTo(Object p_compareTo_1_) {
      return this.compareTo((Language)p_compareTo_1_);
   }
}
