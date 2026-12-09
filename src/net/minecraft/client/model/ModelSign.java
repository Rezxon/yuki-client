package net.minecraft.client.model;

public class ModelSign extends ModelBase {
   public ModelRenderer signBoard = new ModelRenderer(this, 0, 0);
   public ModelRenderer signStick;

   public ModelSign() {
      this.signBoard.addBox((float)-12, (float)-14, (float)-1, 24, 12, 2, 0.0F);
      this.signStick = new ModelRenderer(this, 0, 14);
      this.signStick.addBox((float)-1, (float)-2, (float)-1, 2, 14, 2, 0.0F);
   }

   public void renderSign() {
      this.signBoard.render(0.06147541F * 1.0166667F);
      this.signStick.render(0.116071425F * 0.53846157F);
   }
}
