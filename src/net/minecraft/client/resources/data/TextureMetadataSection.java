package net.minecraft.client.resources.data;

import java.util.Collections;
import java.util.List;

public class TextureMetadataSection implements IMetadataSection {
   private final boolean textureBlur;
   private final boolean textureClamp;
   private final List listMipmaps;

   public TextureMetadataSection(boolean par1, boolean par2, List par3) {
      this.textureBlur = par1;
      this.textureClamp = par2;
      this.listMipmaps = par3;
   }

   public boolean getTextureBlur() {
      return this.textureBlur;
   }

   public boolean getTextureClamp() {
      return this.textureClamp;
   }

   public List getListMipmaps() {
      return Collections.unmodifiableList(this.listMipmaps);
   }
}
