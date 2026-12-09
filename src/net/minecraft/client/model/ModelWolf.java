package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelWolf extends ModelBase {
   public ModelRenderer wolfHeadMain;
   public ModelRenderer wolfBody;
   public ModelRenderer wolfLeg1;
   public ModelRenderer wolfLeg2;
   public ModelRenderer wolfLeg3;
   public ModelRenderer wolfLeg4;
   public ModelRenderer wolfTail;
   public ModelRenderer wolfMane;

   public ModelWolf() {
      float var1 = 0.0F;
      float var2 = 273.375F * 0.049382716F;
      this.wolfHeadMain = new ModelRenderer(this, 0, 0);
      this.wolfHeadMain.addBox((float)-3, (float)-3, (float)-2, 6, 6, 4, var1);
      this.wolfHeadMain.setRotationPoint((float)-1, var2, (float)-7);
      this.wolfBody = new ModelRenderer(this, 18, 14);
      this.wolfBody.addBox((float)-4, (float)-2, (float)-3, 6, 9, 6, var1);
      this.wolfBody.setRotationPoint(0.0F, (float)14, 2.0F);
      this.wolfMane = new ModelRenderer(this, 21, 0);
      this.wolfMane.addBox((float)-4, (float)-3, (float)-3, 8, 6, 7, var1);
      this.wolfMane.setRotationPoint((float)-1, (float)14, 2.0F);
      this.wolfLeg1 = new ModelRenderer(this, 0, 18);
      this.wolfLeg1.addBox((float)-1, 0.0F, (float)-1, 2, 8, 2, var1);
      this.wolfLeg1.setRotationPoint(-16.666666F * 0.15F, (float)16, (float)7);
      this.wolfLeg2 = new ModelRenderer(this, 0, 18);
      this.wolfLeg2.addBox((float)-1, 0.0F, (float)-1, 2, 8, 2, var1);
      this.wolfLeg2.setRotationPoint(0.01948052F * 25.666666F, (float)16, (float)7);
      this.wolfLeg3 = new ModelRenderer(this, 0, 18);
      this.wolfLeg3.addBox((float)-1, 0.0F, (float)-1, 2, 8, 2, var1);
      this.wolfLeg3.setRotationPoint(0.16176471F * -15.454545F, (float)16, (float)-4);
      this.wolfLeg4 = new ModelRenderer(this, 0, 18);
      this.wolfLeg4.addBox((float)-1, 0.0F, (float)-1, 2, 8, 2, var1);
      this.wolfLeg4.setRotationPoint(2.142857F * 0.23333333F, (float)16, (float)-4);
      this.wolfTail = new ModelRenderer(this, 9, 18);
      this.wolfTail.addBox((float)-1, 0.0F, (float)-1, 2, 8, 2, var1);
      this.wolfTail.setRotationPoint((float)-1, (float)12, (float)8);
      this.wolfHeadMain.setTextureOffset(16, 14).addBox((float)-3, (float)-5, 0.0F, 2, 2, 1, var1);
      this.wolfHeadMain.setTextureOffset(16, 14).addBox(1.0F, (float)-5, 0.0F, 2, 2, 1, var1);
      this.wolfHeadMain.setTextureOffset(0, 10).addBox(-0.71428573F * 2.1F, 0.0F, (float)-5, 3, 3, 4, var1);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      super.render(par1, par2, par3, par4, par5, par6, par7);
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      if (this.isChild) {
         float var8 = 2.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, (float)5 * par7, 2.0F * par7);
         this.wolfHeadMain.renderWithRotation(par7);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
         GL11.glTranslatef(0.0F, (float)24 * par7, 0.0F);
         this.wolfBody.render(par7);
         this.wolfLeg1.render(par7);
         this.wolfLeg2.render(par7);
         this.wolfLeg3.render(par7);
         this.wolfLeg4.render(par7);
         this.wolfTail.renderWithRotation(par7);
         this.wolfMane.render(par7);
         GL11.glPopMatrix();
      } else {
         this.wolfHeadMain.renderWithRotation(par7);
         this.wolfBody.render(par7);
         this.wolfLeg1.render(par7);
         this.wolfLeg2.render(par7);
         this.wolfLeg3.render(par7);
         this.wolfLeg4.render(par7);
         this.wolfTail.renderWithRotation(par7);
         this.wolfMane.render(par7);
      }
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      EntityWolf var5 = (EntityWolf)par1;
      if (var5.isAngry()) {
         this.wolfTail.rotateAngleY = 0.0F;
      } else {
         this.wolfTail.rotateAngleY = MathHelper.cos(par2 * 4.6633997F * 0.14285715F) * 1.7894737F * 0.7823529F * par3;
      }

      if (var5.isSitting()) {
         this.wolfMane.setRotationPoint((float)-1, (float)16, (float)-3);
         this.wolfMane.rotateAngleX = 1.6222222F * 0.7746393F;
         this.wolfMane.rotateAngleY = 0.0F;
         this.wolfBody.setRotationPoint(0.0F, (float)18, 0.0F);
         this.wolfBody.rotateAngleX = 1.1052631F * 0.7105984F;
         this.wolfTail.setRotationPoint((float)-1, (float)21, (float)6);
         this.wolfLeg1.setRotationPoint(-2.948718F * 0.84782606F, (float)22, 2.0F);
         this.wolfLeg1.rotateAngleX = 1.0689656F * 4.408364F;
         this.wolfLeg2.setRotationPoint(0.25531915F * 1.9583334F, (float)22, 2.0F);
         this.wolfLeg2.rotateAngleX = 0.8888889F * 5.3014374F;
         this.wolfLeg3.rotateAngleX = 7.472503F * 0.7777778F;
         this.wolfLeg3.setRotationPoint(-3.4385717F * 0.7241379F, (float)17, (float)-4);
         this.wolfLeg4.rotateAngleX = 28.644596F * 0.20289855F;
         this.wolfLeg4.setRotationPoint(1.2586207F * 0.40520546F, (float)17, (float)-4);
      } else {
         this.wolfBody.setRotationPoint(0.0F, (float)14, 2.0F);
         this.wolfBody.rotateAngleX = 1.6206629F * 0.9692308F;
         this.wolfMane.setRotationPoint((float)-1, (float)14, (float)-3);
         this.wolfMane.rotateAngleX = this.wolfBody.rotateAngleX;
         this.wolfTail.setRotationPoint((float)-1, (float)12, (float)8);
         this.wolfLeg1.setRotationPoint(-1.6549295F * 1.5106384F, (float)16, (float)7);
         this.wolfLeg2.setRotationPoint(0.3192771F * 1.5660378F, (float)16, (float)7);
         this.wolfLeg3.setRotationPoint(23.5F * -0.10638298F, (float)16, (float)-4);
         this.wolfLeg4.setRotationPoint(10.6F * 0.04716981F, (float)16, (float)-4);
         this.wolfLeg1.rotateAngleX = MathHelper.cos(par2 * 0.8229529F * 0.8095238F) * 1.0F * 1.4F * par3;
         this.wolfLeg2.rotateAngleX = MathHelper.cos(par2 * 0.7648963F * 0.87096775F + 78.53982F * 0.04F) * 0.32608697F * 4.293333F * par3;
         this.wolfLeg3.rotateAngleX = MathHelper.cos(par2 * 1.8913044F * 0.35224366F + 0.6702064F * 4.6875F) * 0.22988506F * 6.09F * par3;
         this.wolfLeg4.rotateAngleX = MathHelper.cos(par2 * 2.95F * 0.2258305F) * 44.8F * 0.03125F * par3;
      }

      this.wolfHeadMain.rotateAngleZ = var5.getInterestedAngle(par4) + var5.getShakeAngle(par4, 0.0F);
      this.wolfMane.rotateAngleZ = var5.getShakeAngle(par4, -0.062040817F * 1.2894737F);
      this.wolfBody.rotateAngleZ = var5.getShakeAngle(par4, -0.11657143F * 1.372549F);
      this.wolfTail.rotateAngleZ = var5.getShakeAngle(par4, 1.1875F * -0.16842106F);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
      this.wolfHeadMain.rotateAngleX = par5 / (601.60565F * 0.0952381F);
      this.wolfHeadMain.rotateAngleY = par4 / (66.702545F * 0.85897434F);
      this.wolfTail.rotateAngleX = par3;
   }
}
