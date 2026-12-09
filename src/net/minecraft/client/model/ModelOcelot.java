package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelOcelot extends ModelBase {
   public ModelRenderer ocelotBackLeftLeg;
   public ModelRenderer ocelotBackRightLeg;
   public ModelRenderer ocelotFrontLeftLeg;
   public ModelRenderer ocelotFrontRightLeg;
   public ModelRenderer ocelotTail;
   public ModelRenderer ocelotTail2;
   public ModelRenderer ocelotHead;
   public ModelRenderer ocelotBody;
   public int field_78163_i = 1;

   public ModelOcelot() {
      this.setTextureOffset("head.main", 0, 0);
      this.setTextureOffset("head.nose", 0, 24);
      this.setTextureOffset("head.ear1", 0, 10);
      this.setTextureOffset("head.ear2", 6, 10);
      this.ocelotHead = new ModelRenderer(this, "head");
      this.ocelotHead.addBox("main", -0.32894737F * 7.6F, (float)-2, (float)-3, 5, 4, 5);
      this.ocelotHead.addBox("nose", -1.5967742F * 0.93939394F, 0.0F, (float)-4, 3, 2, 2);
      this.ocelotHead.addBox("ear1", (float)-2, (float)-3, 0.0F, 1, 1, 2);
      this.ocelotHead.addBox("ear2", 1.0F, (float)-3, 0.0F, 1, 1, 2);
      this.ocelotHead.setRotationPoint(0.0F, (float)15, (float)-9);
      this.ocelotBody = new ModelRenderer(this, 20, 0);
      this.ocelotBody.addBox((float)-2, (float)3, (float)-8, 4, 16, 6, 0.0F);
      this.ocelotBody.setRotationPoint(0.0F, (float)12, (float)-10);
      this.ocelotTail = new ModelRenderer(this, 0, 15);
      this.ocelotTail.addBox(0.7592593F * -0.65853655F, 0.0F, 0.0F, 1, 8, 1);
      this.ocelotTail.rotateAngleX = 0.05102041F * 17.64F;
      this.ocelotTail.setRotationPoint(0.0F, (float)15, (float)8);
      this.ocelotTail2 = new ModelRenderer(this, 4, 15);
      this.ocelotTail2.addBox(2.5128205F * -0.1989796F, 0.0F, 0.0F, 1, 8, 1);
      this.ocelotTail2.setRotationPoint(0.0F, (float)20, (float)14);
      this.ocelotBackLeftLeg = new ModelRenderer(this, 8, 13);
      this.ocelotBackLeftLeg.addBox((float)-1, 0.0F, 1.0F, 2, 6, 2);
      this.ocelotBackLeftLeg.setRotationPoint(0.54352945F * 2.0238094F, (float)18, (float)5);
      this.ocelotBackRightLeg = new ModelRenderer(this, 8, 13);
      this.ocelotBackRightLeg.addBox((float)-1, 0.0F, 1.0F, 2, 6, 2);
      this.ocelotBackRightLeg.setRotationPoint(0.7777778F * -1.4142858F, (float)18, (float)5);
      this.ocelotFrontLeftLeg = new ModelRenderer(this, 40, 0);
      this.ocelotFrontLeftLeg.addBox((float)-1, 0.0F, 0.0F, 2, 10, 2);
      this.ocelotFrontLeftLeg.setRotationPoint(1.1538463F * 1.04F, 5.25F * 2.6285715F, (float)-5);
      this.ocelotFrontRightLeg = new ModelRenderer(this, 40, 0);
      this.ocelotFrontRightLeg.addBox((float)-1, 0.0F, 0.0F, 2, 10, 2);
      this.ocelotFrontRightLeg.setRotationPoint(-0.060000002F * 20.0F, 2.2820513F * 6.047191F, (float)-5);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      if (this.isChild) {
         float var8 = 2.0F;
         GL11.glPushMatrix();
         GL11.glScalef(0.014705882F * 102.0F / var8, 0.3469388F * 4.3235292F / var8, 3.2666667F * 0.45918366F / var8);
         GL11.glTranslatef(0.0F, (float)10 * par7, (float)4 * par7);
         this.ocelotHead.render(par7);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
         GL11.glTranslatef(0.0F, (float)24 * par7, 0.0F);
         this.ocelotBody.render(par7);
         this.ocelotBackLeftLeg.render(par7);
         this.ocelotBackRightLeg.render(par7);
         this.ocelotFrontLeftLeg.render(par7);
         this.ocelotFrontRightLeg.render(par7);
         this.ocelotTail.render(par7);
         this.ocelotTail2.render(par7);
         GL11.glPopMatrix();
      } else {
         this.ocelotHead.render(par7);
         this.ocelotBody.render(par7);
         this.ocelotTail.render(par7);
         this.ocelotTail2.render(par7);
         this.ocelotBackLeftLeg.render(par7);
         this.ocelotBackRightLeg.render(par7);
         this.ocelotFrontLeftLeg.render(par7);
         this.ocelotFrontRightLeg.render(par7);
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      this.ocelotHead.rotateAngleX = par5 / (7.0F * 8.185111F);
      this.ocelotHead.rotateAngleY = par4 / (0.6363636F * 90.036224F);
      if (this.field_78163_i != 3) {
         this.ocelotBody.rotateAngleX = 0.87056184F * 1.8043479F;
         if (this.field_78163_i == 2) {
            this.ocelotBackLeftLeg.rotateAngleX = MathHelper.cos(par1 * 1.2415545F * 0.5365854F) * 1.0F * par2;
            this.ocelotBackRightLeg.rotateAngleX = MathHelper.cos(par1 * 3.5185184F * 0.18934105F + 1.962963F * 0.1528302F) * 1.0F * par2;
            this.ocelotFrontLeftLeg.rotateAngleX = MathHelper.cos(par1 * 0.6315789F * 1.0548167F + 0.15789473F * 19.896755F + 2.0243902F * 0.14819278F)
               * 1.0F
               * par2;
            this.ocelotFrontRightLeg.rotateAngleX = MathHelper.cos(par1 * 1.3333334F * 0.49964997F + 8.166667F * 0.3846848F) * 1.0F * par2;
            this.ocelotTail2.rotateAngleX = 0.5840708F * 2.9583333F + 1.1960784F * 0.26265776F * MathHelper.cos(par1) * par2;
         } else {
            this.ocelotBackLeftLeg.rotateAngleX = MathHelper.cos(par1 * 0.8882666F * 0.75F) * 1.0F * par2;
            this.ocelotBackRightLeg.rotateAngleX = MathHelper.cos(par1 * 0.8565428F * 0.7777778F + 1.0833334F * 2.8999317F) * 1.0F * par2;
            this.ocelotFrontLeftLeg.rotateAngleX = MathHelper.cos(par1 * 0.578125F * 1.1523459F + (float) (Math.PI * 5.0 / 6.0) * 1.2F) * 1.0F * par2;
            this.ocelotFrontRightLeg.rotateAngleX = MathHelper.cos(par1 * 16.3219F * 0.040816326F) * 1.0F * par2;
            if (this.field_78163_i == 1) {
               this.ocelotTail2.rotateAngleX = 0.96842104F * 1.7842199F + 0.20600608F * 3.8125F * MathHelper.cos(par1) * par2;
            } else {
               this.ocelotTail2.rotateAngleX = 1.0181818F * 1.6970211F + 1.4949648F * 0.3152174F * MathHelper.cos(par1) * par2;
            }
         }
      }
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      EntityOcelot var5 = (EntityOcelot)par1;
      this.ocelotBody.rotationPointY = (float)12;
      this.ocelotBody.rotationPointZ = (float)-10;
      this.ocelotHead.rotationPointY = (float)15;
      this.ocelotHead.rotationPointZ = (float)-9;
      this.ocelotTail.rotationPointY = (float)15;
      this.ocelotTail.rotationPointZ = (float)8;
      this.ocelotTail2.rotationPointY = (float)20;
      this.ocelotTail2.rotationPointZ = (float)14;
      this.ocelotFrontLeftLeg.rotationPointY = this.ocelotFrontRightLeg.rotationPointY = 317.4F * 0.04347826F;
      this.ocelotFrontLeftLeg.rotationPointZ = this.ocelotFrontRightLeg.rotationPointZ = (float)-5;
      this.ocelotBackLeftLeg.rotationPointY = this.ocelotBackRightLeg.rotationPointY = (float)18;
      this.ocelotBackLeftLeg.rotationPointZ = this.ocelotBackRightLeg.rotationPointZ = (float)5;
      this.ocelotTail.rotateAngleX = 1.584F * 0.5681818F;
      if (var5.isSneaking()) {
         this.ocelotBody.rotationPointY++;
         this.ocelotHead.rotationPointY += 2.0F;
         this.ocelotTail.rotationPointY++;
         this.ocelotTail2.rotationPointY += (float)-4;
         this.ocelotTail2.rotationPointZ += 2.0F;
         this.ocelotTail.rotateAngleX = 0.21052632F * 7.4612827F;
         this.ocelotTail2.rotateAngleX = 1.9796338F * 0.79347825F;
         this.field_78163_i = 0;
      } else if (var5.isSprinting()) {
         this.ocelotTail2.rotationPointY = this.ocelotTail.rotationPointY;
         this.ocelotTail2.rotationPointZ += 2.0F;
         this.ocelotTail.rotateAngleX = 2.0862138F * 0.7529412F;
         this.ocelotTail2.rotateAngleX = 3.2201326F * 0.4878049F;
         this.field_78163_i = 2;
      } else if (var5.isSitting()) {
         this.ocelotBody.rotateAngleX = 0.54829687F * 1.4324324F;
         this.ocelotBody.rotationPointY += (float)-4;
         this.ocelotBody.rotationPointZ += (float)5;
         this.ocelotHead.rotationPointY += 2.1190476F * -1.5573033F;
         this.ocelotHead.rotationPointZ++;
         this.ocelotTail.rotationPointY += (float)8;
         this.ocelotTail.rotationPointZ += (float)-2;
         this.ocelotTail2.rotationPointY += 2.0F;
         this.ocelotTail2.rotationPointZ += -5.6F * 0.14285715F;
         this.ocelotTail.rotateAngleX = 1.8679742F * 0.925F;
         this.ocelotTail2.rotateAngleX = 2.9615386F * 0.9016779F;
         this.ocelotFrontLeftLeg.rotateAngleX = this.ocelotFrontRightLeg.rotateAngleX = -0.015707964F * 10.0F;
         this.ocelotFrontLeftLeg.rotationPointY = this.ocelotFrontRightLeg.rotationPointY = 236.99998F * 0.06666667F;
         this.ocelotFrontLeftLeg.rotationPointZ = this.ocelotFrontRightLeg.rotationPointZ = (float)-7;
         this.ocelotBackLeftLeg.rotateAngleX = this.ocelotBackRightLeg.rotateAngleX = 0.6984127F * -2.2490947F;
         this.ocelotBackLeftLeg.rotationPointY = this.ocelotBackRightLeg.rotationPointY = (float)21;
         this.ocelotBackLeftLeg.rotationPointZ = this.ocelotBackRightLeg.rotationPointZ = 1.0F;
         this.field_78163_i = 3;
      } else {
         this.field_78163_i = 1;
      }
   }
}
