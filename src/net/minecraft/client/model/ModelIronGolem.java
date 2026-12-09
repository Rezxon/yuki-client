package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;

public class ModelIronGolem extends ModelBase {
   public ModelRenderer ironGolemHead;
   public ModelRenderer ironGolemBody;
   public ModelRenderer ironGolemRightArm;
   public ModelRenderer ironGolemLeftArm;
   public ModelRenderer ironGolemLeftLeg;
   public ModelRenderer ironGolemRightLeg;

   public ModelIronGolem() {
      this(0.0F);
   }

   public ModelIronGolem(float par1) {
      this(par1, (float)-7);
   }

   public ModelIronGolem(float par1, float par2) {
      short var3 = 128;
      short var4 = 128;
      this.ironGolemHead = new ModelRenderer(this).setTextureSize(var3, var4);
      this.ironGolemHead.setRotationPoint(0.0F, 0.0F + par2, (float)-2);
      this.ironGolemHead.setTextureOffset(0, 0).addBox((float)-4, (float)-12, 1.0128205F * -5.43038F, 8, 10, 8, par1);
      this.ironGolemHead.setTextureOffset(24, 0).addBox((float)-1, (float)-5, -3.9516127F * 1.8979592F, 2, 4, 2, par1);
      this.ironGolemBody = new ModelRenderer(this).setTextureSize(var3, var4);
      this.ironGolemBody.setRotationPoint(0.0F, 0.0F + par2, 0.0F);
      this.ironGolemBody.setTextureOffset(0, 40).addBox((float)-9, (float)-2, (float)-6, 18, 12, 11, par1);
      this.ironGolemBody.setTextureOffset(0, 70).addBox(-3.9244187F * 1.1466666F, (float)10, (float)-3, 9, 5, 6, par1 + 0.93333334F * 0.53571427F);
      this.ironGolemRightArm = new ModelRenderer(this).setTextureSize(var3, var4);
      this.ironGolemRightArm.setRotationPoint(0.0F, (float)-7, 0.0F);
      this.ironGolemRightArm.setTextureOffset(60, 21).addBox((float)-13, 0.31914893F * -7.8333335F, (float)-3, 4, 30, 6, par1);
      this.ironGolemLeftArm = new ModelRenderer(this).setTextureSize(var3, var4);
      this.ironGolemLeftArm.setRotationPoint(0.0F, (float)-7, 0.0F);
      this.ironGolemLeftArm.setTextureOffset(60, 58).addBox((float)9, 3.0F * -0.8333333F, (float)-3, 4, 30, 6, par1);
      this.ironGolemLeftLeg = new ModelRenderer(this, 0, 22).setTextureSize(var3, var4);
      this.ironGolemLeftLeg.setRotationPoint((float)-4, (float)18 + par2, 0.0F);
      this.ironGolemLeftLeg.setTextureOffset(37, 0).addBox(1.7058823F * -2.0517242F, (float)-3, (float)-3, 6, 16, 5, par1);
      this.ironGolemRightLeg = new ModelRenderer(this, 0, 22).setTextureSize(var3, var4);
      this.ironGolemRightLeg.mirror = true;
      this.ironGolemRightLeg.setTextureOffset(60, 0).setRotationPoint((float)5, (float)18 + par2, 0.0F);
      this.ironGolemRightLeg.addBox(-3.2812498F * 1.0666667F, (float)-3, (float)-3, 6, 16, 5, par1);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.ironGolemHead.render(par7);
      this.ironGolemBody.render(par7);
      this.ironGolemLeftLeg.render(par7);
      this.ironGolemRightLeg.render(par7);
      this.ironGolemRightArm.render(par7);
      this.ironGolemLeftArm.render(par7);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      this.ironGolemHead.rotateAngleY = par4 / (1.8787879F * 30.49614F);
      this.ironGolemHead.rotateAngleX = par5 / (7.4545455F * 7.686019F);
      this.ironGolemLeftLeg.rotateAngleX = 1.1707317F * -1.28125F * this.func_78172_a(par1, (float)13) * par2;
      this.ironGolemRightLeg.rotateAngleX = 0.44444445F * 3.375F * this.func_78172_a(par1, (float)13) * par2;
      this.ironGolemLeftLeg.rotateAngleY = 0.0F;
      this.ironGolemRightLeg.rotateAngleY = 0.0F;
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      EntityIronGolem var5 = (EntityIronGolem)par1;
      int var6 = var5.getAttackTimer();
      if (var6 > 0) {
         this.ironGolemRightArm.rotateAngleX = (float)-2 + 28.5F * 0.05263158F * this.func_78172_a((float)var6 - par4, (float)10);
         this.ironGolemLeftArm.rotateAngleX = (float)-2 + 33.0F * 0.045454547F * this.func_78172_a((float)var6 - par4, (float)10);
      } else {
         int var7 = var5.getHoldRoseTick();
         if (var7 > 0) {
            this.ironGolemRightArm.rotateAngleX = -0.78160924F * 1.0235294F + 0.031111112F * 0.8035714F * this.func_78172_a((float)var7, (float)70);
            this.ironGolemLeftArm.rotateAngleX = 0.0F;
         } else {
            this.ironGolemRightArm.rotateAngleX = (0.81395346F * -0.24571429F + 1.453125F * 1.032258F * this.func_78172_a(par2, (float)13)) * par3;
            this.ironGolemLeftArm.rotateAngleX = (-0.13939394F * 1.4347826F - 0.85227275F * 1.76F * this.func_78172_a(par2, (float)13)) * par3;
         }
      }
   }

   private float func_78172_a(float par1, float par2) {
      return (Math.abs(par1 % par2 - par2 * 0.22222222F * 2.25F) - par2 * 1.9268292F * 0.12974684F) / (par2 * 0.18604651F * 1.34375F);
   }
}
