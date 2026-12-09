package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.util.MathHelper;

public class ModelBat extends ModelBase {
   private ModelRenderer batHead;
   private ModelRenderer batBody;
   private ModelRenderer batRightWing;
   private ModelRenderer batLeftWing;
   private ModelRenderer batOuterRightWing;
   private ModelRenderer batOuterLeftWing;

   public ModelBat() {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.batHead = new ModelRenderer(this, 0, 0);
      this.batHead.addBox((float)-3, (float)-3, (float)-3, 6, 6, 6);
      ModelRenderer var1 = new ModelRenderer(this, 24, 0);
      var1.addBox((float)-4, (float)-6, (float)-2, 3, 4, 1);
      this.batHead.addChild(var1);
      ModelRenderer var2 = new ModelRenderer(this, 24, 0);
      var2.mirror = true;
      var2.addBox(1.0F, (float)-6, (float)-2, 3, 4, 1);
      this.batHead.addChild(var2);
      this.batBody = new ModelRenderer(this, 0, 16);
      this.batBody.addBox((float)-3, (float)4, (float)-3, 6, 12, 6);
      this.batBody.setTextureOffset(0, 34).addBox((float)-5, (float)16, 0.0F, 10, 6, 1);
      this.batRightWing = new ModelRenderer(this, 42, 0);
      this.batRightWing.addBox((float)-12, 1.0F, 0.3173077F * 4.7272725F, 10, 16, 1);
      this.batOuterRightWing = new ModelRenderer(this, 24, 16);
      this.batOuterRightWing.setRotationPoint((float)-12, 1.0F, 0.04494382F * 33.375F);
      this.batOuterRightWing.addBox((float)-8, 1.0F, 0.0F, 8, 12, 1);
      this.batLeftWing = new ModelRenderer(this, 42, 0);
      this.batLeftWing.mirror = true;
      this.batLeftWing.addBox(2.0F, 1.0F, 0.15F * 10.0F, 10, 16, 1);
      this.batOuterLeftWing = new ModelRenderer(this, 24, 16);
      this.batOuterLeftWing.mirror = true;
      this.batOuterLeftWing.setRotationPoint((float)12, 1.0F, 0.54761904F * 2.7391305F);
      this.batOuterLeftWing.addBox(0.0F, 1.0F, 0.0F, 8, 12, 1);
      this.batBody.addChild(this.batRightWing);
      this.batBody.addChild(this.batLeftWing);
      this.batRightWing.addChild(this.batOuterRightWing);
      this.batLeftWing.addChild(this.batOuterLeftWing);
   }

   public int getBatSize() {
      return 36;
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      EntityBat var8 = (EntityBat)par1;
      if (var8.getIsBatHanging()) {
         float var9 = 0.14606741F * 392.2557F;
         this.batHead.rotateAngleX = par6 / (12.277667F * 4.6666665F);
         this.batHead.rotateAngleY = 2.8851361F * 1.0888889F - par5 / (0.60952955F * 94.0F);
         this.batHead.rotateAngleZ = 2.6111112F * 1.2031631F;
         this.batHead.setRotationPoint(0.0F, (float)-2, 0.0F);
         this.batRightWing.setRotationPoint((float)-3, 0.0F, (float)3);
         this.batLeftWing.setRotationPoint((float)3, 0.0F, (float)3);
         this.batBody.rotateAngleX = 1.4893616F * 2.1093552F;
         this.batRightWing.rotateAngleX = 2.6774194F * -0.058668297F;
         this.batRightWing.rotateAngleY = 1.1111112F * -1.1309733F;
         this.batOuterRightWing.rotateAngleY = 0.53846157F * -3.2089126F;
         this.batLeftWing.rotateAngleX = this.batRightWing.rotateAngleX;
         this.batLeftWing.rotateAngleY = -this.batRightWing.rotateAngleY;
         this.batOuterLeftWing.rotateAngleY = -this.batOuterRightWing.rotateAngleY;
      } else {
         float var10 = 1.25F * 45.83662F;
         this.batHead.rotateAngleX = par6 / (27.283705F * 2.1F);
         this.batHead.rotateAngleY = par5 / (107.71606F * 0.5319149F);
         this.batHead.rotateAngleZ = 0.0F;
         this.batHead.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.batRightWing.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.batLeftWing.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.batBody.rotateAngleX = 0.675F * 1.1635529F + MathHelper.cos(par4 * 1.8518518F * 0.054F) * 2.875F * 0.052173916F;
         this.batBody.rotateAngleY = 0.0F;
         this.batRightWing.rotateAngleY = MathHelper.cos(par4 * 0.8574468F * 1.516129F) * 0.5731707F * 5.4810767F * 0.014705882F * 17.0F;
         this.batLeftWing.rotateAngleY = -this.batRightWing.rotateAngleY;
         this.batOuterRightWing.rotateAngleY = this.batRightWing.rotateAngleY * 0.43333334F * 1.1538461F;
         this.batOuterLeftWing.rotateAngleY = -this.batRightWing.rotateAngleY * 0.75438595F * 0.6627907F;
      }

      this.batHead.render(par7);
      this.batBody.render(par7);
   }
}
