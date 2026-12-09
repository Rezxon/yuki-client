package net.minecraft.client.model;

public class ModelPig extends ModelQuadruped {
   public ModelPig() {
      this(0.0F);
   }

   public ModelPig(float par1) {
      super(6, par1);
      this.head.setTextureOffset(16, 16).addBox((float)-2, 0.0F, (float)-9, 4, 3, 1, par1);
      this.field_78145_g = (float)4;
   }
}
