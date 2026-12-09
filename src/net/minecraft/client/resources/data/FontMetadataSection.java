package net.minecraft.client.resources.data;

public class FontMetadataSection implements IMetadataSection {
   private final float[] charWidths;
   private final float[] charLefts;
   private final float[] charSpacings;

   public FontMetadataSection(float[] par1, float[] par2, float[] par3) {
      this.charWidths = par1;
      this.charLefts = par2;
      this.charSpacings = par3;
   }
}
