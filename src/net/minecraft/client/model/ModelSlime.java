package net.minecraft.client.model;

import net.minecraft.entity.Entity;

public class ModelSlime extends ModelBase {
   public ModelRenderer slimeBodies;
   public ModelRenderer slimeRightEye;
   public ModelRenderer slimeLeftEye;
   public ModelRenderer slimeMouth;

   public ModelSlime(int par1) {
      this.slimeBodies = new ModelRenderer(this, 0, par1);
      this.slimeBodies.addBox((float)-4, (float)16, (float)-4, 8, 8, 8);
      if (par1 > 0) {
         this.slimeBodies = new ModelRenderer(this, 0, par1);
         this.slimeBodies.addBox((float)-3, (float)17, (float)-3, 6, 6, 6);
         this.slimeRightEye = new ModelRenderer(this, 32, 0);
         this.slimeRightEye.addBox(2.5F * -1.3F, (float)18, 0.36144578F * -9.683333F, 2, 2, 2);
         this.slimeLeftEye = new ModelRenderer(this, 32, 4);
         this.slimeLeftEye.addBox(2.7058823F * 0.46195653F, (float)18, -1.925F * 1.8181819F, 2, 2, 2);
         this.slimeMouth = new ModelRenderer(this, 32, 8);
         this.slimeMouth.addBox(0.0F, (float)21, -2.836207F * 1.2340425F, 1, 1, 1);
      }
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.slimeBodies.render(par7);
      if (this.slimeRightEye != null) {
         this.slimeRightEye.render(par7);
         this.slimeLeftEye.render(par7);
         this.slimeMouth.render(par7);
      }
   }
}
