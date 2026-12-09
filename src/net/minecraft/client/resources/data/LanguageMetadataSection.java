package net.minecraft.client.resources.data;

import java.util.Collection;

public class LanguageMetadataSection implements IMetadataSection {
   private final Collection languages;

   public LanguageMetadataSection(Collection par1) {
      this.languages = par1;
   }

   public Collection getLanguages() {
      return this.languages;
   }
}
