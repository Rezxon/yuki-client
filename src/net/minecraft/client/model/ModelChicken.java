package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelChicken extends ModelBase {
   public ModelRenderer head;
   public ModelRenderer body;
   public ModelRenderer rightLeg;
   public ModelRenderer leftLeg;
   public ModelRenderer rightWing;
   public ModelRenderer leftWing;
   public ModelRenderer bill;
   public ModelRenderer chin;

   public ModelChicken() {
      byte var1 = 16;
      this.head = new ModelRenderer(this, 0, 0);
      this.head.addBox((float)-2, (float)-6, (float)-2, 4, 6, 3, 0.0F);
      this.head.setRotationPoint(0.0F, (float)(-1 + var1), (float)-4);
      this.bill = new ModelRenderer(this, 14, 0);
      this.bill.addBox((float)-2, (float)-4, (float)-4, 4, 2, 2, 0.0F);
      this.bill.setRotationPoint(0.0F, (float)(-1 + var1), (float)-4);
      this.chin = new ModelRenderer(this, 14, 4);
      this.chin.addBox((float)-1, (float)-2, (float)-3, 2, 2, 2, 0.0F);
      this.chin.setRotationPoint(0.0F, (float)(-1 + var1), (float)-4);
      this.body = new ModelRenderer(this, 0, 9);
      this.body.addBox((float)-3, (float)-4, (float)-3, 6, 8, 6, 0.0F);
      this.body.setRotationPoint(0.0F, (float)var1, 0.0F);
      this.rightLeg = new ModelRenderer(this, 26, 0);
      this.rightLeg.addBox((float)-1, 0.0F, (float)-3, 3, 5, 3);
      this.rightLeg.setRotationPoint((float)-2, (float)(3 + var1), 1.0F);
      this.leftLeg = new ModelRenderer(this, 26, 0);
      this.leftLeg.addBox((float)-1, 0.0F, (float)-3, 3, 5, 3);
      this.leftLeg.setRotationPoint(1.0F, (float)(3 + var1), 1.0F);
      this.rightWing = new ModelRenderer(this, 24, 13);
      this.rightWing.addBox(0.0F, 0.0F, (float)-3, 1, 4, 6);
      this.rightWing.setRotationPoint((float)-4, (float)(-3 + var1), 0.0F);
      this.leftWing = new ModelRenderer(this, 24, 13);
      this.leftWing.addBox((float)-1, 0.0F, (float)-3, 1, 4, 6);
      this.leftWing.setRotationPoint((float)4, (float)(-3 + var1), 0.0F);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      if (this.isChild) {
         float var8 = 2.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, (float)5 * par7, 2.0F * par7);
         this.head.render(par7);
         this.bill.render(par7);
         this.chin.render(par7);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
         GL11.glTranslatef(0.0F, (float)24 * par7, 0.0F);
         this.body.render(par7);
         this.rightLeg.render(par7);
         this.leftLeg.render(par7);
         this.rightWing.render(par7);
         this.leftWing.render(par7);
         GL11.glPopMatrix();
      } else {
         this.head.render(par7);
         this.bill.render(par7);
         this.chin.render(par7);
         this.body.render(par7);
         this.rightLeg.render(par7);
         this.leftLeg.render(par7);
         this.rightWing.render(par7);
         this.leftWing.render(par7);
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      this.head.rotateAngleX = par5 / (465.52817F * 0.12307692F);
      this.head.rotateAngleY = par4 / (3.5384614F * 16.192286F);
      this.bill.rotateAngleX = this.head.rotateAngleX;
      this.bill.rotateAngleY = this.head.rotateAngleY;
      this.chin.rotateAngleX = this.head.rotateAngleX;
      this.chin.rotateAngleY = this.head.rotateAngleY;
      this.body.rotateAngleX = 1.6896552F * 0.929655F;
      this.rightLeg.rotateAngleX = MathHelper.cos(par1 * 0.4710505F * 1.4142857F) * 3.5F * 0.4F * par2;
      this.leftLeg.rotateAngleX = MathHelper.cos(par1 * 1.6F * 0.41637498F + 2.7227137F * 1.1538461F) * 0.13636364F * 10.266666F * par2;
      this.rightWing.rotateAngleZ = par3;
      this.leftWing.rotateAngleZ = -par3;
   }
}
