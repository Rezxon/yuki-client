package net.minecraft.client.model;

public class ModelCow extends ModelQuadruped {
   public ModelCow() {
      super(12, 0.0F);
      this.head = new ModelRenderer(this, 0, 0);
      this.head.addBox((float)-4, (float)-4, (float)-6, 8, 8, 6, 0.0F);
      this.head.setRotationPoint(0.0F, (float)4, (float)-8);
      this.head.setTextureOffset(22, 0).addBox((float)-5, (float)-5, (float)-4, 1, 3, 1, 0.0F);
      this.head.setTextureOffset(22, 0).addBox((float)4, (float)-5, (float)-4, 1, 3, 1, 0.0F);
      this.body = new ModelRenderer(this, 18, 4);
      this.body.addBox((float)-6, (float)-10, (float)-7, 12, 18, 10, 0.0F);
      this.body.setRotationPoint(0.0F, (float)5, 2.0F);
      this.body.setTextureOffset(52, 0).addBox((float)-2, 2.0F, (float)-8, 4, 6, 1);
      this.leg1.rotationPointX--;
      this.leg2.rotationPointX++;
      this.leg1.rotationPointZ += 0.0F;
      this.leg2.rotationPointZ += 0.0F;
      this.leg3.rotationPointX--;
      this.leg4.rotationPointX++;
      this.leg3.rotationPointZ--;
      this.leg4.rotationPointZ--;
      this.field_78151_h += 2.0F;
   }
}
