package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;

public class ModelSheep1 extends ModelQuadruped {
   private float headRotationAngleX;

   public ModelSheep1() {
      super(12, 0.0F);
      this.head = new ModelRenderer(this, 0, 0);
      this.head.addBox((float)-3, (float)-4, (float)-4, 6, 6, 6, 1.5769231F * 0.3804878F);
      this.head.setRotationPoint(0.0F, (float)6, (float)-8);
      this.body = new ModelRenderer(this, 28, 8);
      this.body.addBox((float)-4, (float)-10, (float)-7, 8, 16, 6, 7.0F * 0.25F);
      this.body.setRotationPoint(0.0F, (float)5, 2.0F);
      float var1 = 0.7372882F * 0.6781609F;
      this.leg1 = new ModelRenderer(this, 0, 16);
      this.leg1.addBox((float)-2, 0.0F, (float)-2, 4, 6, 4, var1);
      this.leg1.setRotationPoint((float)-3, (float)12, (float)7);
      this.leg2 = new ModelRenderer(this, 0, 16);
      this.leg2.addBox((float)-2, 0.0F, (float)-2, 4, 6, 4, var1);
      this.leg2.setRotationPoint((float)3, (float)12, (float)7);
      this.leg3 = new ModelRenderer(this, 0, 16);
      this.leg3.addBox((float)-2, 0.0F, (float)-2, 4, 6, 4, var1);
      this.leg3.setRotationPoint((float)-3, (float)12, (float)-5);
      this.leg4 = new ModelRenderer(this, 0, 16);
      this.leg4.addBox((float)-2, 0.0F, (float)-2, 4, 6, 4, var1);
      this.leg4.setRotationPoint((float)3, (float)12, (float)-5);
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      super.setLivingAnimations(par1, par2, par3, par4);
      this.head.rotationPointY = (float)6 + ((EntitySheep)par1).getHeadRotationPointY(par4) * (float)9;
      this.headRotationAngleX = ((EntitySheep)par1).getHeadRotationAngleX(par4);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
      this.head.rotateAngleX = this.headRotationAngleX;
   }
}
