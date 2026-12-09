package net.minecraft.client.model;

import net.minecraft.entity.Entity;

public class ModelEnderman extends ModelBiped {
   public boolean isCarrying;
   public boolean isAttacking;

   public ModelEnderman() {
      super(0.0F, (float)-14, 64, 32);
      float var1 = (float)-14;
      float var2 = 0.0F;
      this.bipedHeadwear = new ModelRenderer(this, 0, 16);
      this.bipedHeadwear.addBox((float)-4, (float)-8, (float)-4, 8, 8, 8, var2 - 0.20512821F * 2.4375F);
      this.bipedHeadwear.setRotationPoint(0.0F, 0.0F + var1, 0.0F);
      this.bipedBody = new ModelRenderer(this, 32, 16);
      this.bipedBody.addBox((float)-4, 0.0F, (float)-2, 8, 12, 4, var2);
      this.bipedBody.setRotationPoint(0.0F, 0.0F + var1, 0.0F);
      this.bipedRightArm = new ModelRenderer(this, 56, 0);
      this.bipedRightArm.addBox((float)-1, (float)-2, (float)-1, 2, 30, 2, var2);
      this.bipedRightArm.setRotationPoint((float)-3, 2.0F + var1, 0.0F);
      this.bipedLeftArm = new ModelRenderer(this, 56, 0);
      this.bipedLeftArm.mirror = true;
      this.bipedLeftArm.addBox((float)-1, (float)-2, (float)-1, 2, 30, 2, var2);
      this.bipedLeftArm.setRotationPoint((float)5, 2.0F + var1, 0.0F);
      this.bipedLeftLeg = new ModelRenderer(this, 56, 0);
      this.bipedLeftLeg.addBox((float)-1, 0.0F, (float)-1, 2, 30, 2, var2);
      this.bipedLeftLeg.setRotationPoint((float)-2, (float)12 + var1, 0.0F);
      this.bipedRightLeg = new ModelRenderer(this, 56, 0);
      this.bipedRightLeg.mirror = true;
      this.bipedRightLeg.addBox((float)-1, 0.0F, (float)-1, 2, 30, 2, var2);
      this.bipedRightLeg.setRotationPoint(2.0F, (float)12 + var1, 0.0F);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
      this.bipedHead.showModel = true;
      float var8 = (float)-14;
      this.bipedBody.rotateAngleX = 0.0F;
      this.bipedBody.rotationPointY = var8;
      this.bipedBody.rotationPointZ = (float)0;
      this.bipedLeftLeg.rotateAngleX -= 0.0F;
      this.bipedRightLeg.rotateAngleX -= 0.0F;
      this.bipedRightArm.rotateAngleX = (float)((double)this.bipedRightArm.rotateAngleX * 0.1 * 5.0);
      this.bipedLeftArm.rotateAngleX = (float)((double)this.bipedLeftArm.rotateAngleX * 0.8076922780663315 * 0.61904764F);
      this.bipedLeftLeg.rotateAngleX = (float)((double)this.bipedLeftLeg.rotateAngleX * 0.36486486016267233 * 1.3703704F);
      this.bipedRightLeg.rotateAngleX = (float)((double)this.bipedRightLeg.rotateAngleX * 1.2222222F * 0.4090909135243125);
      float var9 = 0.24086022F * 1.6607143F;
      if (this.bipedRightArm.rotateAngleX > var9) {
         this.bipedRightArm.rotateAngleX = var9;
      }

      if (this.bipedLeftArm.rotateAngleX > var9) {
         this.bipedLeftArm.rotateAngleX = var9;
      }

      if (this.bipedRightArm.rotateAngleX < -var9) {
         this.bipedRightArm.rotateAngleX = -var9;
      }

      if (this.bipedLeftArm.rotateAngleX < -var9) {
         this.bipedLeftArm.rotateAngleX = -var9;
      }

      if (this.bipedLeftLeg.rotateAngleX > var9) {
         this.bipedLeftLeg.rotateAngleX = var9;
      }

      if (this.bipedRightLeg.rotateAngleX > var9) {
         this.bipedRightLeg.rotateAngleX = var9;
      }

      if (this.bipedLeftLeg.rotateAngleX < -var9) {
         this.bipedLeftLeg.rotateAngleX = -var9;
      }

      if (this.bipedRightLeg.rotateAngleX < -var9) {
         this.bipedRightLeg.rotateAngleX = -var9;
      }

      if (this.isCarrying) {
         this.bipedRightArm.rotateAngleX = -0.16666667F * 3.0F;
         this.bipedLeftArm.rotateAngleX = 0.61290324F * -0.81578946F;
         this.bipedRightArm.rotateAngleZ = 0.20588236F * 0.24285714F;
         this.bipedLeftArm.rotateAngleZ = 0.037037037F * -1.35F;
      }

      this.bipedRightArm.rotationPointZ = 0.0F;
      this.bipedLeftArm.rotationPointZ = 0.0F;
      this.bipedLeftLeg.rotationPointZ = 0.0F;
      this.bipedRightLeg.rotationPointZ = 0.0F;
      this.bipedLeftLeg.rotationPointY = (float)9 + var8;
      this.bipedRightLeg.rotationPointY = (float)9 + var8;
      this.bipedHead.rotationPointZ = (float)0;
      this.bipedHead.rotationPointY = var8 + 1.0F;
      this.bipedHeadwear.rotationPointX = this.bipedHead.rotationPointX;
      this.bipedHeadwear.rotationPointY = this.bipedHead.rotationPointY;
      this.bipedHeadwear.rotationPointZ = this.bipedHead.rotationPointZ;
      this.bipedHeadwear.rotateAngleX = this.bipedHead.rotateAngleX;
      this.bipedHeadwear.rotateAngleY = this.bipedHead.rotateAngleY;
      this.bipedHeadwear.rotateAngleZ = this.bipedHead.rotateAngleZ;
      if (this.isAttacking) {
         float var10 = 1.0F;
         this.bipedHead.rotationPointY -= var10 * (float)5;
      }
   }
}
