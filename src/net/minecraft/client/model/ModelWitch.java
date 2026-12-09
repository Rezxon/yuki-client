package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelWitch extends ModelVillager {
   public boolean field_82900_g;
   private ModelRenderer field_82901_h = new ModelRenderer(this).setTextureSize(64, 128);
   private ModelRenderer witchHat;

   public ModelWitch(float par1) {
      super(par1, 0.0F, 64, 128);
      this.field_82901_h.setRotationPoint(0.0F, (float)-2, 0.0F);
      this.field_82901_h.setTextureOffset(0, 0).addBox(0.0F, (float)3, 0.7244898F * -9.316901F, 1, 1, 1, 0.26666668F * -0.93749994F);
      this.villagerNose.addChild(this.field_82901_h);
      this.witchHat = new ModelRenderer(this).setTextureSize(64, 128);
      this.witchHat.setRotationPoint((float)-5, -33.206894F * 0.30208334F, (float)-5);
      this.witchHat.setTextureOffset(0, 64).addBox(0.0F, 0.0F, 0.0F, 10, 2, 10);
      this.villagerHead.addChild(this.witchHat);
      ModelRenderer var2 = new ModelRenderer(this).setTextureSize(64, 128);
      var2.setRotationPoint(3.4027777F * 0.51428574F, (float)-4, 2.0F);
      var2.setTextureOffset(0, 76).addBox(0.0F, 0.0F, 0.0F, 7, 4, 7);
      var2.rotateAngleX = -0.10471976F * 0.5F;
      var2.rotateAngleZ = 0.95652175F * 0.027369937F;
      this.witchHat.addChild(var2);
      ModelRenderer var3 = new ModelRenderer(this).setTextureSize(64, 128);
      var3.setRotationPoint(0.4920635F * 3.5564516F, (float)-4, 2.0F);
      var3.setTextureOffset(0, 87).addBox(0.0F, 0.0F, 0.0F, 4, 4, 4);
      var3.rotateAngleX = -0.12341971F * 0.8484849F;
      var3.rotateAngleZ = 0.12736186F * 0.41111112F;
      var2.addChild(var3);
      ModelRenderer var4 = new ModelRenderer(this).setTextureSize(64, 128);
      var4.setRotationPoint(40.0F * 0.04375F, (float)-2, 2.0F);
      var4.setTextureOffset(0, 95).addBox(0.0F, 0.0F, 0.0F, 1, 2, 1, 1.0111111F * 0.24725275F);
      var4.rotateAngleX = 0.4528302F * -0.46251225F;
      var4.rotateAngleZ = 0.11126474F * 0.9411765F;
      var3.addChild(var4);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
      this.villagerNose.offsetX = this.villagerNose.offsetY = this.villagerNose.offsetZ = 0.0F;
      float var8 = 0.0053333333F * 1.875F * (float)(par7.getEntityId() % 10);
      this.villagerNose.rotateAngleX = MathHelper.sin((float)par7.ticksExisted * var8)
         * 1.3651686F
         * 3.2962964F
         * (float) (Math.PI * 7.0 / 5.0)
         * 0.71428573F
         / (float)180;
      this.villagerNose.rotateAngleY = 0.0F;
      this.villagerNose.rotateAngleZ = MathHelper.cos((float)par7.ticksExisted * var8) * 1.3243244F * 1.887755F * 1.4923077F * 2.105191F / (float)180;
      if (this.field_82900_g) {
         this.villagerNose.rotateAngleX = -0.88988763F * 1.0113636F;
         this.villagerNose.offsetZ = -0.11484375F * 0.81632656F;
         this.villagerNose.offsetY = 0.16915761F * 1.1084337F;
      }
   }
}
