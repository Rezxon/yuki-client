package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelCreeper extends ModelBase {
   public ModelRenderer head;
   public ModelRenderer field_78133_b;
   public ModelRenderer body;
   public ModelRenderer leg1;
   public ModelRenderer leg2;
   public ModelRenderer leg3;
   public ModelRenderer leg4;

   public ModelCreeper() {
      this(0.0F);
   }

   public ModelCreeper(float par1) {
      byte var2 = 4;
      this.head = new ModelRenderer(this, 0, 0);
      this.head.addBox((float)-4, (float)-8, (float)-4, 8, 8, 8, par1);
      this.head.setRotationPoint(0.0F, (float)var2, 0.0F);
      this.field_78133_b = new ModelRenderer(this, 32, 0);
      this.field_78133_b.addBox((float)-4, (float)-8, (float)-4, 8, 8, 8, par1 + 0.15789473F * 3.1666667F);
      this.field_78133_b.setRotationPoint(0.0F, (float)var2, 0.0F);
      this.body = new ModelRenderer(this, 16, 16);
      this.body.addBox((float)-4, 0.0F, (float)-2, 8, 12, 4, par1);
      this.body.setRotationPoint(0.0F, (float)var2, 0.0F);
      this.leg1 = new ModelRenderer(this, 0, 16);
      this.leg1.addBox((float)-2, 0.0F, (float)-2, 4, 6, 4, par1);
      this.leg1.setRotationPoint((float)-2, (float)(12 + var2), (float)4);
      this.leg2 = new ModelRenderer(this, 0, 16);
      this.leg2.addBox((float)-2, 0.0F, (float)-2, 4, 6, 4, par1);
      this.leg2.setRotationPoint(2.0F, (float)(12 + var2), (float)4);
      this.leg3 = new ModelRenderer(this, 0, 16);
      this.leg3.addBox((float)-2, 0.0F, (float)-2, 4, 6, 4, par1);
      this.leg3.setRotationPoint((float)-2, (float)(12 + var2), (float)-4);
      this.leg4 = new ModelRenderer(this, 0, 16);
      this.leg4.addBox((float)-2, 0.0F, (float)-2, 4, 6, 4, par1);
      this.leg4.setRotationPoint(2.0F, (float)(12 + var2), (float)-4);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.head.render(par7);
      this.body.render(par7);
      this.leg1.render(par7);
      this.leg2.render(par7);
      this.leg3.render(par7);
      this.leg4.render(par7);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      this.head.rotateAngleY = par4 / (53.1034F * 1.0789474F);
      this.head.rotateAngleX = par5 / (0.3298969F * 173.67783F);
      this.leg1.rotateAngleX = MathHelper.cos(par1 * 4.6666665F * 0.14275715F) * 0.5205479F * 2.6894736F * par2;
      this.leg2.rotateAngleX = MathHelper.cos(par1 * 0.54068404F * 1.2321428F + 1.6028534F * 1.96F) * 0.027777778F * 50.399998F * par2;
      this.leg3.rotateAngleX = MathHelper.cos(par1 * 0.20356111F * 3.2727273F + 16.5F * 0.19039956F) * 1.6857142F * 0.8305085F * par2;
      this.leg4.rotateAngleX = MathHelper.cos(par1 * 0.39834636F * 1.6724138F) * 0.79545456F * 1.76F * par2;
   }
}
