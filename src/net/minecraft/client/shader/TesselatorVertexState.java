package net.minecraft.client.shader;

public class TesselatorVertexState {
   private int[] rawBuffer;
   private int rawBufferIndex;
   private int vertexCount;
   private boolean hasTexture;
   private boolean hasBrightness;
   private boolean hasNormals;
   private boolean hasColor;

   public TesselatorVertexState(int[] par1, int par2, int par3, boolean par4, boolean par5, boolean par6, boolean par7) {
      this.rawBuffer = par1;
      this.rawBufferIndex = par2;
      this.vertexCount = par3;
      this.hasTexture = par4;
      this.hasBrightness = par5;
      this.hasNormals = par6;
      this.hasColor = par7;
   }

   public int[] getRawBuffer() {
      return this.rawBuffer;
   }

   public int getRawBufferIndex() {
      return this.rawBufferIndex;
   }

   public int getVertexCount() {
      return this.vertexCount;
   }

   public boolean getHasTexture() {
      return this.hasTexture;
   }

   public boolean getHasBrightness() {
      return this.hasBrightness;
   }

   public boolean getHasNormals() {
      return this.hasNormals;
   }

   public boolean getHasColor() {
      return this.hasColor;
   }

   public void addTessellatorVertexState(TesselatorVertexState tsv) {
      if (tsv != null) {
         if (tsv.hasBrightness != this.hasBrightness || tsv.hasColor != this.hasColor || tsv.hasNormals != this.hasNormals || tsv.hasTexture != this.hasTexture
            )
          {
            throw new IllegalArgumentException("Incompatible vertex states");
         }

         int var2 = this.rawBufferIndex + tsv.rawBufferIndex;
         int[] var3 = new int[var2];
         System.arraycopy(this.rawBuffer, 0, var3, 0, this.rawBufferIndex);
         System.arraycopy(tsv.rawBuffer, 0, var3, this.rawBufferIndex, tsv.rawBufferIndex);
         this.rawBuffer = var3;
         this.rawBufferIndex = var2;
         this.vertexCount = this.vertexCount + tsv.vertexCount;
      }
   }
}
