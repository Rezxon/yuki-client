package net.minecraft.client.model;

public class ModelChest extends ModelBase {
   public ModelRenderer chestLid = new ModelRenderer(this, 0, 0).setTextureSize(64, 64);
   public ModelRenderer chestBelow;
   public ModelRenderer chestKnob;

   public ModelChest() {
      this.chestLid.addBox(0.0F, (float)-5, (float)-14, 14, 5, 14, 0.0F);
      this.chestLid.rotationPointX = 1.0F;
      this.chestLid.rotationPointY = (float)7;
      this.chestLid.rotationPointZ = (float)15;
      this.chestKnob = new ModelRenderer(this, 0, 0).setTextureSize(64, 64);
      this.chestKnob.addBox((float)-1, (float)-2, (float)-15, 2, 4, 1, 0.0F);
      this.chestKnob.rotationPointX = (float)8;
      this.chestKnob.rotationPointY = (float)7;
      this.chestKnob.rotationPointZ = (float)15;
      this.chestBelow = new ModelRenderer(this, 0, 19).setTextureSize(64, 64);
      this.chestBelow.addBox(0.0F, 0.0F, 0.0F, 14, 10, 14, 0.0F);
      this.chestBelow.rotationPointX = 1.0F;
      this.chestBelow.rotationPointY = (float)6;
      this.chestBelow.rotationPointZ = 1.0F;
   }

   public void renderAll() {
      this.chestKnob.rotateAngleX = this.chestLid.rotateAngleX;
      this.chestLid.render(0.73333335F * 0.08522727F);
      this.chestKnob.render(0.007653061F * 8.166667F);
      this.chestBelow.render(0.0078125F * 8.0F);
   }
}
