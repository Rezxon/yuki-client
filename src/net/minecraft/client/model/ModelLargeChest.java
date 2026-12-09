package net.minecraft.client.model;

public class ModelLargeChest extends ModelChest {
   public ModelLargeChest() {
      this.chestLid = new ModelRenderer(this, 0, 0).setTextureSize(128, 64);
      this.chestLid.addBox(0.0F, (float)-5, (float)-14, 30, 5, 14, 0.0F);
      this.chestLid.rotationPointX = 1.0F;
      this.chestLid.rotationPointY = (float)7;
      this.chestLid.rotationPointZ = (float)15;
      this.chestKnob = new ModelRenderer(this, 0, 0).setTextureSize(128, 64);
      this.chestKnob.addBox((float)-1, (float)-2, (float)-15, 2, 4, 1, 0.0F);
      this.chestKnob.rotationPointX = (float)16;
      this.chestKnob.rotationPointY = (float)7;
      this.chestKnob.rotationPointZ = (float)15;
      this.chestBelow = new ModelRenderer(this, 0, 19).setTextureSize(128, 64);
      this.chestBelow.addBox(0.0F, 0.0F, 0.0F, 30, 10, 14, 0.0F);
      this.chestBelow.rotationPointX = 1.0F;
      this.chestBelow.rotationPointY = (float)6;
      this.chestBelow.rotationPointZ = 1.0F;
   }
}
