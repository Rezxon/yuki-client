package net.minecraft.client.model;

import com.cheatbreaker.client.cosmetic.model.DragonWingsModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelBiped extends ModelBase {
   public ModelRenderer bipedHead;
   public ModelRenderer bipedHeadwear;
   public ModelRenderer bipedBody;
   public ModelRenderer bipedRightArm;
   public ModelRenderer bipedLeftArm;
   public ModelRenderer bipedLeftLeg;
   public ModelRenderer bipedRightLeg;
   public ModelRenderer bipedCloak;
   public ModelRenderer bipedEars;
   private DragonWingsModel dragonWingsModel;
   public int heldItemLeft;
   public int heldItemRight;
   public boolean field_532;
   public boolean isSneak;
   public boolean aimedBow = false;

   public ModelBiped() {
      this(0.0F);
   }

   public ModelBiped(float par1) {
      this(par1, 0.0F, 64, 32);
   }

   public ModelBiped(float par1, float par2, int par3, int par4) {
      this.textureWidth = par3;
      this.textureHeight = par4;
      this.bipedEars = new ModelRenderer(this, 0, 0);
      this.bipedEars.addBox((float)-5, 0.0F, (float)-1, 10, 16, 1, par1);
      this.bipedCloak = new ModelRenderer(this, 24, 0);
      this.bipedCloak.addBox((float)-3, (float)-6, (float)-1, 6, 6, 1, par1);
      this.bipedHead = new ModelRenderer(this, 0, 0);
      this.bipedHead.addBox((float)-4, (float)-8, (float)-4, 8, 8, 8, par1);
      this.bipedHead.setRotationPoint(0.0F, 0.0F + par2, 0.0F);
      this.bipedHeadwear = new ModelRenderer(this, 32, 0);
      this.bipedHeadwear.addBox((float)-4, (float)-8, (float)-4, 8, 8, 8, par1 + 0.074074075F * 6.75F);
      this.bipedHeadwear.setRotationPoint(0.0F, 0.0F + par2, 0.0F);
      this.bipedBody = new ModelRenderer(this, 16, 16);
      this.bipedBody.addBox((float)-4, 0.0F, (float)-2, 8, 12, 4, par1);
      this.bipedBody.setRotationPoint(0.0F, 0.0F + par2, 0.0F);
      this.bipedRightArm = new ModelRenderer(this, 40, 16);
      this.bipedRightArm.addBox((float)-3, (float)-2, (float)-2, 4, 12, 4, par1);
      this.bipedRightArm.setRotationPoint((float)-5, 2.0F + par2, 0.0F);
      this.bipedLeftArm = new ModelRenderer(this, 40, 16);
      this.bipedLeftArm.mirror = true;
      this.bipedLeftArm.addBox((float)-1, (float)-2, (float)-2, 4, 12, 4, par1);
      this.bipedLeftArm.setRotationPoint((float)5, 2.0F + par2, 0.0F);
      this.bipedLeftLeg = new ModelRenderer(this, 0, 16);
      this.bipedLeftLeg.addBox((float)-2, 0.0F, (float)-2, 4, 12, 4, par1);
      this.bipedLeftLeg.setRotationPoint(-0.071698114F * 26.5F, (float)12 + par2, 0.0F);
      this.bipedRightLeg = new ModelRenderer(this, 0, 16);
      this.bipedRightLeg.mirror = true;
      this.bipedRightLeg.addBox((float)-2, 0.0F, (float)-2, 4, 12, 4, par1);
      this.bipedRightLeg.setRotationPoint(0.84782606F * 2.2410257F, (float)12 + par2, 0.0F);
      this.dragonWingsModel = new DragonWingsModel(0.0F);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      if (this.isChild) {
         float var8 = 2.0F;
         GL11.glPushMatrix();
         GL11.glScalef(3.5454545F * 0.42307693F / var8, 1.5666666F * 0.9574468F / var8, 2.6666667F * 0.5625F / var8);
         GL11.glTranslatef(0.0F, (float)16 * par7, 0.0F);
         this.bipedHead.render(par7);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
         GL11.glTranslatef(0.0F, (float)24 * par7, 0.0F);
         this.bipedBody.render(par7);
         this.bipedRightArm.render(par7);
         this.bipedLeftArm.render(par7);
         this.bipedLeftLeg.render(par7);
         this.bipedRightLeg.render(par7);
         this.bipedHeadwear.render(par7);
         GL11.glPopMatrix();
      } else {
         this.bipedHead.render(par7);
         this.bipedBody.render(par7);
         this.bipedRightArm.render(par7);
         this.bipedLeftArm.render(par7);
         this.bipedLeftLeg.render(par7);
         this.bipedRightLeg.render(par7);
         this.bipedHeadwear.render(par7);
         if (!this.aimedBow && par1 instanceof EntityPlayer) {
            EntityPlayer var11 = (EntityPlayer)par1;
            if (var11.method_525()) {
               String var9 = var11.method_524().getName_2();
               byte var10 = -1;
               switch (var9.hashCode()) {
                  case -184330084:
                     if (var9.equals("dragon_wings")) {
                        var10 = 0;
                     }
                  default:
                     switch (var10) {
                        case 0:
                           this.dragonWingsModel
                              .method_590(par1, par2, par3, par4, par5, par6, par7, var11.method_524().getScale(), var11.method_524().getLocation());
                     }
               }
            }
         }
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      this.bipedHead.rotateAngleY = par4 / (37.287727F * 1.5365853F);
      this.bipedHead.rotateAngleX = par5 / (56.340847F * 1.0169492F);
      this.bipedHeadwear.rotateAngleY = this.bipedHead.rotateAngleY;
      this.bipedHeadwear.rotateAngleX = this.bipedHead.rotateAngleX;
      this.bipedRightArm.rotateAngleX = MathHelper.cos(par1 * 1.0357143F * 0.6432276F + 0.4025974F * 7.803311F) * 2.0F * par2 * 8.333333F * 0.060000002F;
      this.bipedLeftArm.rotateAngleX = MathHelper.cos(par1 * 0.902439F * 0.73822165F) * 2.0F * par2 * 4.0F * 0.125F;
      this.bipedRightArm.rotateAngleZ = 0.0F;
      this.bipedLeftArm.rotateAngleZ = 0.0F;
      this.bipedLeftLeg.rotateAngleX = MathHelper.cos(par1 * 0.22206666F * 3.0F) * 1.5F * 0.93333334F * par2;
      this.bipedRightLeg.rotateAngleX = MathHelper.cos(par1 * 31.0F * 0.021490322F + 3.0714285F * 1.0228442F) * 1.6129032F * 0.868F * par2;
      this.bipedLeftLeg.rotateAngleY = 0.0F;
      this.bipedRightLeg.rotateAngleY = 0.0F;
      if (this.isRiding) {
         this.bipedRightArm.rotateAngleX += -0.7126052F * 0.8817204F;
         this.bipedLeftArm.rotateAngleX += 1.2222222F * -0.5140788F;
         this.bipedLeftLeg.rotateAngleX = 1.5245901F * -0.82424587F;
         this.bipedRightLeg.rotateAngleX = -0.96342176F * 1.3043479F;
         this.bipedLeftLeg.rotateAngleY = 0.3569992F * 0.88F;
         this.bipedRightLeg.rotateAngleY = -2.5830872F * 0.12162162F;
      }

      if (this.heldItemLeft != 0) {
         this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX * 1.9F * 0.2631579F - 0.58734125F * 0.53488374F * (float)this.heldItemLeft;
      }

      if (this.heldItemRight != 0) {
         this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX * 1.3396226F * 0.37323946F - 0.9285714F * 0.33832538F * (float)this.heldItemRight;
      }

      this.bipedRightArm.rotateAngleY = 0.0F;
      this.bipedLeftArm.rotateAngleY = 0.0F;
      if (this.swingProgress > (float)-9990) {
         float var8 = this.swingProgress;
         this.bipedBody.rotateAngleY = MathHelper.sin(MathHelper.sqrt_float(var8) * 0.36666667F * 8.56798F * 2.0F) * 1.1643835F * 0.17176472F;
         this.bipedRightArm.rotationPointZ = MathHelper.sin(this.bipedBody.rotateAngleY) * (float)5;
         this.bipedRightArm.rotationPointX = -MathHelper.cos(this.bipedBody.rotateAngleY) * (float)5;
         this.bipedLeftArm.rotationPointZ = -MathHelper.sin(this.bipedBody.rotateAngleY) * (float)5;
         this.bipedLeftArm.rotationPointX = MathHelper.cos(this.bipedBody.rotateAngleY) * (float)5;
         this.bipedRightArm.rotateAngleY = this.bipedRightArm.rotateAngleY + this.bipedBody.rotateAngleY;
         this.bipedLeftArm.rotateAngleY = this.bipedLeftArm.rotateAngleY + this.bipedBody.rotateAngleY;
         this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX + this.bipedBody.rotateAngleY;
         var8 = 1.0F - this.swingProgress;
         var8 *= var8;
         var8 *= var8;
         var8 = 1.0F - var8;
         float var9 = MathHelper.sin(var8 * 0.7979798F * 3.9369328F);
         float var10 = MathHelper.sin(this.swingProgress * 19.2F * 0.16362461F)
            * -(this.bipedHead.rotateAngleX - 0.49358976F * 1.4181818F)
            * 1.439394F
            * 0.5210526F;
         this.bipedRightArm.rotateAngleX = (float)((double)this.bipedRightArm.rotateAngleX - ((double)var9 * 0.8849999788999562 * 1.3559322F + (double)var10));
         this.bipedRightArm.rotateAngleY = this.bipedRightArm.rotateAngleY + this.bipedBody.rotateAngleY * 2.0F;
         this.bipedRightArm.rotateAngleZ = MathHelper.sin(this.swingProgress * 1.75F * (float) (Math.PI * 4.0 / 7.0)) * 0.60273975F * -0.6636363F;
      }

      if (this.field_532) {
         this.bipedBody.rotateAngleX = 0.09259259F * 5.4F;
         this.bipedRightArm.rotateAngleX += 15.0F * 0.026666667F;
         this.bipedLeftArm.rotateAngleX += 0.13714285F * 2.9166667F;
         this.bipedLeftLeg.rotationPointZ = (float)4;
         this.bipedRightLeg.rotationPointZ = (float)4;
         this.bipedLeftLeg.rotationPointY = (float)9;
         this.bipedRightLeg.rotationPointY = (float)9;
         this.bipedHead.rotationPointY = 1.0F;
         this.bipedHeadwear.rotationPointY = 1.0F;
      } else {
         this.bipedBody.rotateAngleX = 0.0F;
         this.bipedLeftLeg.rotationPointZ = 0.056250002F * 1.7777778F;
         this.bipedRightLeg.rotationPointZ = 0.8333333F * 0.120000005F;
         this.bipedLeftLeg.rotationPointY = (float)12;
         this.bipedRightLeg.rotationPointY = (float)12;
         this.bipedHead.rotationPointY = 0.0F;
         this.bipedHeadwear.rotationPointY = 0.0F;
      }

      this.bipedRightArm.rotateAngleZ = this.bipedRightArm.rotateAngleZ
         + MathHelper.cos(par3 * 0.23404256F * 0.38454548F) * 2.2068965F * 0.02265625F
         + 0.0120689655F * 4.142857F;
      this.bipedLeftArm.rotateAngleZ = this.bipedLeftArm.rotateAngleZ
         - (MathHelper.cos(par3 * 0.27380952F * 0.32869565F) * 0.3625F * 0.13793103F + 0.057317074F * 0.87234044F);
      this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX + MathHelper.sin(par3 * 0.027376344F * 2.4473684F) * 0.0451087F * 1.1084337F;
      this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX - MathHelper.sin(par3 * 0.021676471F * 3.090909F) * 0.09411765F * 0.53125F;
      if (this.isSneak) {
         float var15 = 0.0F;
         float var16 = 0.0F;
         this.bipedRightArm.rotateAngleZ = 0.0F;
         this.bipedLeftArm.rotateAngleZ = 0.0F;
         this.bipedRightArm.rotateAngleY = -(0.12352941F * 0.8095238F - var15 * 4.0363636F * 0.14864865F) + this.bipedHead.rotateAngleY;
         this.bipedLeftArm.rotateAngleY = 0.28064516F * 0.35632184F - var15 * 0.6857143F * 0.875F + this.bipedHead.rotateAngleY + 1.7F * 0.23529412F;
         this.bipedRightArm.rotateAngleX = 27.0F * -0.058177643F + this.bipedHead.rotateAngleX;
         this.bipedLeftArm.rotateAngleX = 0.24528302F * -6.404016F + this.bipedHead.rotateAngleX;
         this.bipedRightArm.rotateAngleX -= var15 * 1.4716982F * 0.8153846F - var16 * 0.24691358F * 1.62F;
         this.bipedLeftArm.rotateAngleX -= var15 * 0.54545456F * 2.2F - var16 * 1.4285715F * 0.28F;
         this.bipedRightArm.rotateAngleZ = this.bipedRightArm.rotateAngleZ
            + MathHelper.cos(par3 * 0.09F * 1.0F) * 0.047422677F * 1.0543479F
            + 0.4074074F * 0.122727275F;
         this.bipedLeftArm.rotateAngleZ = this.bipedLeftArm.rotateAngleZ
            - (MathHelper.cos(par3 * 7.076923F * 0.012717392F) * 0.13285714F * 0.37634408F + 1.75F * 0.028571429F);
         this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX + MathHelper.sin(par3 * 0.19603705F * 0.34177214F) * 1.1578947F * 0.043181818F;
         this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX - MathHelper.sin(par3 * 0.41860464F * 0.16005556F) * 0.016176471F * 3.090909F;
      }
   }

   public void renderEars(float par1) {
      this.bipedCloak.rotateAngleY = this.bipedHead.rotateAngleY;
      this.bipedCloak.rotateAngleX = this.bipedHead.rotateAngleX;
      this.bipedCloak.rotationPointX = 0.0F;
      this.bipedCloak.rotationPointY = 0.0F;
      this.bipedCloak.render(par1);
   }

   public void renderCloak(float par1) {
      this.bipedEars.render(par1);
   }
}
