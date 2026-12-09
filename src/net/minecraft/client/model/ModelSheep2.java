package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;

public class ModelSheep2 extends ModelQuadruped {
   private float field_78153_i;

   public ModelSheep2() {
      super(12, 0.0F);
      this.head = new ModelRenderer(this, 0, 0);
      this.head.addBox((float)-3, (float)-4, (float)-6, 6, 6, 8, 0.0F);
      this.head.setRotationPoint(0.0F, (float)6, (float)-8);
      this.body = new ModelRenderer(this, 28, 8);
      this.body.addBox((float)-4, (float)-10, (float)-7, 8, 16, 6, 0.0F);
      this.body.setRotationPoint(0.0F, (float)5, 2.0F);
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      super.setLivingAnimations(par1, par2, par3, par4);
      this.head.rotationPointY = (float)6 + ((EntitySheep)par1).getHeadRotationPointY(par4) * (float)9;
      this.field_78153_i = ((EntitySheep)par1).getHeadRotationAngleX(par4);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
      this.head.rotateAngleX = this.field_78153_i;
   }
}
