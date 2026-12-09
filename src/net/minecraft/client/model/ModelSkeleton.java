package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;

public class ModelSkeleton extends ModelZombie {
   public ModelSkeleton() {
      this(0.0F);
   }

   public ModelSkeleton(float par1) {
      super(par1, 0.0F, 64, 32);
      this.bipedRightArm = new ModelRenderer(this, 40, 16);
      this.bipedRightArm.addBox((float)-1, (float)-2, (float)-1, 2, 12, 2, par1);
      this.bipedRightArm.setRotationPoint((float)-5, 2.0F, 0.0F);
      this.bipedLeftArm = new ModelRenderer(this, 40, 16);
      this.bipedLeftArm.mirror = true;
      this.bipedLeftArm.addBox((float)-1, (float)-2, (float)-1, 2, 12, 2, par1);
      this.bipedLeftArm.setRotationPoint((float)5, 2.0F, 0.0F);
      this.bipedLeftLeg = new ModelRenderer(this, 0, 16);
      this.bipedLeftLeg.addBox((float)-1, 0.0F, (float)-1, 2, 12, 2, par1);
      this.bipedLeftLeg.setRotationPoint((float)-2, (float)12, 0.0F);
      this.bipedRightLeg = new ModelRenderer(this, 0, 16);
      this.bipedRightLeg.mirror = true;
      this.bipedRightLeg.addBox((float)-1, 0.0F, (float)-1, 2, 12, 2, par1);
      this.bipedRightLeg.setRotationPoint(2.0F, (float)12, 0.0F);
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      this.isSneak = ((EntitySkeleton)par1).getSkeletonType() == 1;
      super.setLivingAnimations(par1, par2, par3, par4);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
   }
}
