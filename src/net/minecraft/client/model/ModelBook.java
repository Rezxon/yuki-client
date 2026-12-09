package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelBook extends ModelBase {
   public ModelRenderer coverRight = new ModelRenderer(this).setTextureOffset(0, 0).addBox((float)-6, (float)-5, 0.0F, 6, 10, 0);
   public ModelRenderer coverLeft = new ModelRenderer(this).setTextureOffset(16, 0).addBox(0.0F, (float)-5, 0.0F, 6, 10, 0);
   public ModelRenderer pagesRight = new ModelRenderer(this).setTextureOffset(0, 10).addBox(0.0F, (float)-4, 0.15873016F * -6.237F, 5, 8, 1);
   public ModelRenderer pagesLeft = new ModelRenderer(this).setTextureOffset(12, 10).addBox(0.0F, (float)-4, -0.01625F * 0.61538464F, 5, 8, 1);
   public ModelRenderer flippingPageRight = new ModelRenderer(this).setTextureOffset(24, 10).addBox(0.0F, (float)-4, 0.0F, 5, 8, 0);
   public ModelRenderer flippingPageLeft = new ModelRenderer(this).setTextureOffset(24, 10).addBox(0.0F, (float)-4, 0.0F, 5, 8, 0);
   public ModelRenderer bookSpine = new ModelRenderer(this).setTextureOffset(12, 0).addBox((float)-1, (float)-5, 0.0F, 2, 10, 0);

   public ModelBook() {
      this.coverRight.setRotationPoint(0.0F, 0.0F, (float)-1);
      this.coverLeft.setRotationPoint(0.0F, 0.0F, 1.0F);
      this.bookSpine.rotateAngleY = 2.2222223F * 0.70685834F;
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.coverRight.render(par7);
      this.coverLeft.render(par7);
      this.bookSpine.render(par7);
      this.pagesRight.render(par7);
      this.pagesLeft.render(par7);
      this.flippingPageRight.render(par7);
      this.flippingPageLeft.render(par7);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      float var8 = (MathHelper.sin(par1 * 0.053513512F * 0.37373737F) * 1.15F * 0.08695652F + 0.71875F * 1.7391304F) * par4;
      this.coverRight.rotateAngleY = 0.64835167F * 4.845507F + var8;
      this.coverLeft.rotateAngleY = -var8;
      this.pagesRight.rotateAngleY = var8;
      this.pagesLeft.rotateAngleY = -var8;
      this.flippingPageRight.rotateAngleY = var8 - var8 * 2.0F * par2;
      this.flippingPageLeft.rotateAngleY = var8 - var8 * 2.0F * par3;
      this.pagesRight.rotationPointX = MathHelper.sin(var8);
      this.pagesLeft.rotationPointX = MathHelper.sin(var8);
      this.flippingPageRight.rotationPointX = MathHelper.sin(var8);
      this.flippingPageLeft.rotationPointX = MathHelper.sin(var8);
   }
}
