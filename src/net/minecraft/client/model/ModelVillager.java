package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelVillager extends ModelBase {
   public ModelRenderer villagerHead;
   public ModelRenderer villagerBody;
   public ModelRenderer villagerArms;
   public ModelRenderer rightVillagerLeg;
   public ModelRenderer leftVillagerLeg;
   public ModelRenderer villagerNose;

   public ModelVillager(float par1) {
      this(par1, 0.0F, 64, 64);
   }

   public ModelVillager(float par1, float par2, int par3, int par4) {
      this.villagerHead = new ModelRenderer(this).setTextureSize(par3, par4);
      this.villagerHead.setRotationPoint(0.0F, 0.0F + par2, 0.0F);
      this.villagerHead.setTextureOffset(0, 0).addBox((float)-4, (float)-10, (float)-4, 8, 10, 8, par1);
      this.villagerNose = new ModelRenderer(this).setTextureSize(par3, par4);
      this.villagerNose.setRotationPoint(0.0F, par2 - 2.0F, 0.0F);
      this.villagerNose.setTextureOffset(24, 0).addBox((float)-1, (float)-1, (float)-6, 2, 4, 2, par1);
      this.villagerHead.addChild(this.villagerNose);
      this.villagerBody = new ModelRenderer(this).setTextureSize(par3, par4);
      this.villagerBody.setRotationPoint(0.0F, 0.0F + par2, 0.0F);
      this.villagerBody.setTextureOffset(16, 20).addBox((float)-4, 0.0F, (float)-3, 8, 12, 6, par1);
      this.villagerBody.setTextureOffset(0, 38).addBox((float)-4, 0.0F, (float)-3, 8, 18, 6, par1 + 0.19444445F * 2.5714285F);
      this.villagerArms = new ModelRenderer(this).setTextureSize(par3, par4);
      this.villagerArms.setRotationPoint(0.0F, 0.0F + par2 + 2.0F, 0.0F);
      this.villagerArms.setTextureOffset(44, 22).addBox((float)-8, (float)-2, (float)-2, 4, 8, 4, par1);
      this.villagerArms.setTextureOffset(44, 22).addBox((float)4, (float)-2, (float)-2, 4, 8, 4, par1);
      this.villagerArms.setTextureOffset(40, 38).addBox((float)-4, 2.0F, (float)-2, 8, 4, 4, par1);
      this.rightVillagerLeg = new ModelRenderer(this, 0, 22).setTextureSize(par3, par4);
      this.rightVillagerLeg.setRotationPoint((float)-2, (float)12 + par2, 0.0F);
      this.rightVillagerLeg.addBox((float)-2, 0.0F, (float)-2, 4, 12, 4, par1);
      this.leftVillagerLeg = new ModelRenderer(this, 0, 22).setTextureSize(par3, par4);
      this.leftVillagerLeg.mirror = true;
      this.leftVillagerLeg.setRotationPoint(2.0F, (float)12 + par2, 0.0F);
      this.leftVillagerLeg.addBox((float)-2, 0.0F, (float)-2, 4, 12, 4, par1);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.villagerHead.render(par7);
      this.villagerBody.render(par7);
      this.rightVillagerLeg.render(par7);
      this.leftVillagerLeg.render(par7);
      this.villagerArms.render(par7);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      this.villagerHead.rotateAngleY = par4 / (91.67324F * 0.625F);
      this.villagerHead.rotateAngleX = par5 / (30.438381F * 1.882353F);
      this.villagerArms.rotationPointY = (float)3;
      this.villagerArms.rotationPointZ = (float)-1;
      this.villagerArms.rotateAngleX = 2.9333334F * -0.2556818F;
      this.rightVillagerLeg.rotateAngleX = MathHelper.cos(par1 * 2.0F * 0.3331F) * 0.73913044F * 1.8941176F * par2 * 0.021052632F * 23.75F;
      this.leftVillagerLeg.rotateAngleX = MathHelper.cos(par1 * 0.27906978F * 2.3872166F + 1.0422535F * 3.014231F)
         * 2.3513513F
         * 0.5954023F
         * par2
         * 1.9591837F
         * 0.25520834F;
      this.rightVillagerLeg.rotateAngleY = 0.0F;
      this.leftVillagerLeg.rotateAngleY = 0.0F;
   }
}
