package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSpider extends ModelBase {
   public ModelRenderer spiderHead;
   public ModelRenderer spiderNeck;
   public ModelRenderer spiderBody;
   public ModelRenderer spiderLeg1;
   public ModelRenderer spiderLeg2;
   public ModelRenderer spiderLeg3;
   public ModelRenderer spiderLeg4;
   public ModelRenderer spiderLeg5;
   public ModelRenderer spiderLeg6;
   public ModelRenderer spiderLeg7;
   public ModelRenderer spiderLeg8;

   public ModelSpider() {
      float var1 = 0.0F;
      byte var2 = 15;
      this.spiderHead = new ModelRenderer(this, 32, 4);
      this.spiderHead.addBox((float)-4, (float)-4, (float)-8, 8, 8, 8, var1);
      this.spiderHead.setRotationPoint(0.0F, (float)var2, (float)-3);
      this.spiderNeck = new ModelRenderer(this, 0, 0);
      this.spiderNeck.addBox((float)-3, (float)-3, (float)-3, 6, 6, 6, var1);
      this.spiderNeck.setRotationPoint(0.0F, (float)var2, 0.0F);
      this.spiderBody = new ModelRenderer(this, 0, 12);
      this.spiderBody.addBox((float)-5, (float)-4, (float)-6, 10, 8, 12, var1);
      this.spiderBody.setRotationPoint(0.0F, (float)var2, (float)9);
      this.spiderLeg1 = new ModelRenderer(this, 18, 0);
      this.spiderLeg1.addBox((float)-15, (float)-1, (float)-1, 16, 2, 2, var1);
      this.spiderLeg1.setRotationPoint((float)-4, (float)var2, 2.0F);
      this.spiderLeg2 = new ModelRenderer(this, 18, 0);
      this.spiderLeg2.addBox((float)-1, (float)-1, (float)-1, 16, 2, 2, var1);
      this.spiderLeg2.setRotationPoint((float)4, (float)var2, 2.0F);
      this.spiderLeg3 = new ModelRenderer(this, 18, 0);
      this.spiderLeg3.addBox((float)-15, (float)-1, (float)-1, 16, 2, 2, var1);
      this.spiderLeg3.setRotationPoint((float)-4, (float)var2, 1.0F);
      this.spiderLeg4 = new ModelRenderer(this, 18, 0);
      this.spiderLeg4.addBox((float)-1, (float)-1, (float)-1, 16, 2, 2, var1);
      this.spiderLeg4.setRotationPoint((float)4, (float)var2, 1.0F);
      this.spiderLeg5 = new ModelRenderer(this, 18, 0);
      this.spiderLeg5.addBox((float)-15, (float)-1, (float)-1, 16, 2, 2, var1);
      this.spiderLeg5.setRotationPoint((float)-4, (float)var2, 0.0F);
      this.spiderLeg6 = new ModelRenderer(this, 18, 0);
      this.spiderLeg6.addBox((float)-1, (float)-1, (float)-1, 16, 2, 2, var1);
      this.spiderLeg6.setRotationPoint((float)4, (float)var2, 0.0F);
      this.spiderLeg7 = new ModelRenderer(this, 18, 0);
      this.spiderLeg7.addBox((float)-15, (float)-1, (float)-1, 16, 2, 2, var1);
      this.spiderLeg7.setRotationPoint((float)-4, (float)var2, (float)-1);
      this.spiderLeg8 = new ModelRenderer(this, 18, 0);
      this.spiderLeg8.addBox((float)-1, (float)-1, (float)-1, 16, 2, 2, var1);
      this.spiderLeg8.setRotationPoint((float)4, (float)var2, (float)-1);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.spiderHead.render(par7);
      this.spiderNeck.render(par7);
      this.spiderBody.render(par7);
      this.spiderLeg1.render(par7);
      this.spiderLeg2.render(par7);
      this.spiderLeg3.render(par7);
      this.spiderLeg4.render(par7);
      this.spiderLeg5.render(par7);
      this.spiderLeg6.render(par7);
      this.spiderLeg7.render(par7);
      this.spiderLeg8.render(par7);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      this.spiderHead.rotateAngleY = par4 / (17.333334F * 3.3055255F);
      this.spiderHead.rotateAngleX = par5 / (0.18181819F * 315.12677F);
      float var8 = 0.84823006F * 0.9259259F;
      this.spiderLeg1.rotateAngleZ = -var8;
      this.spiderLeg2.rotateAngleZ = var8;
      this.spiderLeg3.rotateAngleZ = -var8 * 0.8310769F * 0.89041096F;
      this.spiderLeg4.rotateAngleZ = var8 * 0.03125F * 23.68F;
      this.spiderLeg5.rotateAngleZ = -var8 * 0.3901818F * 1.8965517F;
      this.spiderLeg6.rotateAngleZ = var8 * 0.7301333F * 1.0135136F;
      this.spiderLeg7.rotateAngleZ = -var8;
      this.spiderLeg8.rotateAngleZ = var8;
      float var9 = (float)0;
      float var10 = 0.38828674F * 1.0113636F;
      this.spiderLeg1.rotateAngleY = var10 * 2.0F + var9;
      this.spiderLeg2.rotateAngleY = -var10 * 2.0F - var9;
      this.spiderLeg3.rotateAngleY = var10 * 1.0F + var9;
      this.spiderLeg4.rotateAngleY = -var10 * 1.0F - var9;
      this.spiderLeg5.rotateAngleY = -var10 * 1.0F + var9;
      this.spiderLeg6.rotateAngleY = var10 * 1.0F - var9;
      this.spiderLeg7.rotateAngleY = -var10 * 2.0F + var9;
      this.spiderLeg8.rotateAngleY = var10 * 2.0F - var9;
      float var11 = -(MathHelper.cos(par1 * 1.2042845F * 0.5531915F * 2.0F + 0.0F) * 0.2857143F * 1.4F) * par2;
      float var12 = -(MathHelper.cos(par1 * 1.2463768F * 0.5345093F * 2.0F + 3.6035917F * 0.8717949F) * 2.8F * 0.14285715F) * par2;
      float var13 = -(MathHelper.cos(par1 * 3.19776F * 0.20833333F * 2.0F + 0.7933315F * 1.98F) * 4.0F * 0.1F) * par2;
      float var14 = -(MathHelper.cos(par1 * 2.43163F * 0.2739726F * 2.0F + 1.25F * (float) (Math.PI * 6.0 / 5.0)) * 3.8461537F * 0.104F) * par2;
      float var15 = Math.abs(MathHelper.sin(par1 * 0.559608F * 1.1904762F + 0.0F) * 0.8611111F * 0.46451613F) * par2;
      float var16 = Math.abs(MathHelper.sin(par1 * 0.4693682F * 1.4193548F + 0.39175257F * 8.019329F) * 0.20930232F * 1.9111112F) * par2;
      float var17 = Math.abs(MathHelper.sin(par1 * 12.666667F * 0.052594732F + 0.82978725F * 1.893011F) * 0.5897436F * 0.67826086F) * par2;
      float var18 = Math.abs(MathHelper.sin(par1 * 0.75F * 0.8882666F + 1.2463768F * 3.7808704F) * 0.3322034F * 1.2040817F) * par2;
      this.spiderLeg1.rotateAngleY += var11;
      this.spiderLeg2.rotateAngleY += -var11;
      this.spiderLeg3.rotateAngleY += var12;
      this.spiderLeg4.rotateAngleY += -var12;
      this.spiderLeg5.rotateAngleY += var13;
      this.spiderLeg6.rotateAngleY += -var13;
      this.spiderLeg7.rotateAngleY += var14;
      this.spiderLeg8.rotateAngleY += -var14;
      this.spiderLeg1.rotateAngleZ += var15;
      this.spiderLeg2.rotateAngleZ += -var15;
      this.spiderLeg3.rotateAngleZ += var16;
      this.spiderLeg4.rotateAngleZ += -var16;
      this.spiderLeg5.rotateAngleZ += var17;
      this.spiderLeg6.rotateAngleZ += -var17;
      this.spiderLeg7.rotateAngleZ += var18;
      this.spiderLeg8.rotateAngleZ += -var18;
   }
}
