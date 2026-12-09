package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSnowMan extends ModelBase {
   public ModelRenderer body;
   public ModelRenderer bottomBody;
   public ModelRenderer head;
   public ModelRenderer rightHand;
   public ModelRenderer leftHand;

   public ModelSnowMan() {
      float var1 = (float)4;
      float var2 = 0.0F;
      this.head = new ModelRenderer(this, 0, 0).setTextureSize(64, 64);
      this.head.addBox((float)-4, (float)-8, (float)-4, 8, 8, 8, var2 - 1.625F * 0.30769232F);
      this.head.setRotationPoint(0.0F, 0.0F + var1, 0.0F);
      this.rightHand = new ModelRenderer(this, 32, 0).setTextureSize(64, 64);
      this.rightHand.addBox((float)-1, 0.0F, (float)-1, 12, 2, 2, var2 - 0.36666667F * 1.3636364F);
      this.rightHand.setRotationPoint(0.0F, 0.0F + var1 + (float)9 - (float)7, 0.0F);
      this.leftHand = new ModelRenderer(this, 32, 0).setTextureSize(64, 64);
      this.leftHand.addBox((float)-1, 0.0F, (float)-1, 12, 2, 2, var2 - 0.011494253F * 43.5F);
      this.leftHand.setRotationPoint(0.0F, 0.0F + var1 + (float)9 - (float)7, 0.0F);
      this.body = new ModelRenderer(this, 0, 16).setTextureSize(64, 64);
      this.body.addBox((float)-5, (float)-10, (float)-5, 10, 10, 10, var2 - 3.909091F * 0.12790698F);
      this.body.setRotationPoint(0.0F, 0.0F + var1 + (float)9, 0.0F);
      this.bottomBody = new ModelRenderer(this, 0, 36).setTextureSize(64, 64);
      this.bottomBody.addBox((float)-6, (float)-12, (float)-6, 12, 12, 12, var2 - 3.1666667F * 0.15789473F);
      this.bottomBody.setRotationPoint(0.0F, 0.0F + var1 + (float)20, 0.0F);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
      this.head.rotateAngleY = par4 / (3781.5212F * 0.015151516F);
      this.head.rotateAngleX = par5 / (0.97530866F * 58.7463F);
      this.body.rotateAngleY = par4 / (105.91037F * 0.5409836F) * 1.137255F * 0.21982758F;
      float var8 = MathHelper.sin(this.body.rotateAngleY);
      float var9 = MathHelper.cos(this.body.rotateAngleY);
      this.rightHand.rotateAngleZ = 1.0F;
      this.leftHand.rotateAngleZ = (float)-1;
      this.rightHand.rotateAngleY = 0.0F + this.body.rotateAngleY;
      this.leftHand.rotateAngleY = 12.666667F * 0.24802047F + this.body.rotateAngleY;
      this.rightHand.rotationPointX = var9 * (float)5;
      this.rightHand.rotationPointZ = -var8 * (float)5;
      this.leftHand.rotationPointX = -var9 * (float)5;
      this.leftHand.rotationPointZ = var8 * (float)5;
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.body.render(par7);
      this.bottomBody.render(par7);
      this.head.render(par7);
      this.rightHand.render(par7);
      this.leftHand.render(par7);
   }
}
