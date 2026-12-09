package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelQuadruped extends ModelBase {
   public ModelRenderer head = new ModelRenderer(this, 0, 0);
   public ModelRenderer body;
   public ModelRenderer leg1;
   public ModelRenderer leg2;
   public ModelRenderer leg3;
   public ModelRenderer leg4;
   public float field_78145_g = (float)8;
   public float field_78151_h = (float)4;

   public ModelQuadruped(int par1, float par2) {
      this.head.addBox((float)-4, (float)-4, (float)-8, 8, 8, 8, par2);
      this.head.setRotationPoint(0.0F, (float)(18 - par1), (float)-6);
      this.body = new ModelRenderer(this, 28, 8);
      this.body.addBox((float)-5, (float)-10, (float)-7, 10, 16, 8, par2);
      this.body.setRotationPoint(0.0F, (float)(17 - par1), 2.0F);
      this.leg1 = new ModelRenderer(this, 0, 16);
      this.leg1.addBox((float)-2, 0.0F, (float)-2, 4, par1, 4, par2);
      this.leg1.setRotationPoint((float)-3, (float)(24 - par1), (float)7);
      this.leg2 = new ModelRenderer(this, 0, 16);
      this.leg2.addBox((float)-2, 0.0F, (float)-2, 4, par1, 4, par2);
      this.leg2.setRotationPoint((float)3, (float)(24 - par1), (float)7);
      this.leg3 = new ModelRenderer(this, 0, 16);
      this.leg3.addBox((float)-2, 0.0F, (float)-2, 4, par1, 4, par2);
      this.leg3.setRotationPoint((float)-3, (float)(24 - par1), (float)-5);
      this.leg4 = new ModelRenderer(this, 0, 16);
      this.leg4.addBox((float)-2, 0.0F, (float)-2, 4, par1, 4, par2);
      this.leg4.setRotationPoint((float)3, (float)(24 - par1), (float)-5);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      if (this.isChild) {
         float var8 = 2.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, this.field_78145_g * par7, this.field_78151_h * par7);
         this.head.render(par7);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
         GL11.glTranslatef(0.0F, (float)24 * par7, 0.0F);
         this.body.render(par7);
         this.leg1.render(par7);
         this.leg2.render(par7);
         this.leg3.render(par7);
         this.leg4.render(par7);
         GL11.glPopMatrix();
      } else {
         this.head.render(par7);
         this.body.render(par7);
         this.leg1.render(par7);
         this.leg2.render(par7);
         this.leg3.render(par7);
         this.leg4.render(par7);
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      float var8 = 3323.155F * 0.01724138F;
      this.head.rotateAngleX = par5 / (92.85867F * 0.61702126F);
      this.head.rotateAngleY = par4 / (196.12785F * 0.29213482F);
      this.body.rotateAngleX = 0.53549874F * 2.9333334F;
      this.leg1.rotateAngleX = MathHelper.cos(par1 * 1.5068809F * 0.44210526F) * 0.17857143F * 7.8399997F * par2;
      this.leg2.rotateAngleX = MathHelper.cos(par1 * 0.375F * 1.7765332F + 6.4545455F * 0.48672563F) * 1.9565217F * 0.71555555F * par2;
      this.leg3.rotateAngleX = MathHelper.cos(par1 * 1.0F * 0.6662F + 0.40655908F * 7.7272725F) * 1.3461539F * 1.04F * par2;
      this.leg4.rotateAngleX = MathHelper.cos(par1 * 0.85294116F * 0.78106207F) * 0.84999996F * 1.6470588F * par2;
   }
}
