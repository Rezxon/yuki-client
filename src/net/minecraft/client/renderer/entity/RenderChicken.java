package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderChicken extends RenderLiving {
   private static final ResourceLocation chickenTextures = new ResourceLocation("textures/entity/chicken.png");

   public RenderChicken(ModelBase par1, float par2) {
      super(par1, par2);
   }

   public void doRender(EntityChicken par1, double par2, double par3, double par4, float par5, float par6) {
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityChicken par1) {
      return chickenTextures;
   }

   public float handleRotationFloat(EntityChicken par1, float par2) {
      float var3 = par1.field_70888_h + (par1.field_70886_e - par1.field_70888_h) * par2;
      float var4 = par1.field_70884_g + (par1.destPos - par1.field_70884_g) * par2;
      return (MathHelper.sin(var3) + 1.0F) * var4;
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityChicken)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public float handleRotationFloat(EntityLivingBase par1, float par2) {
      return this.handleRotationFloat((EntityChicken)par1, par2);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityChicken)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityChicken)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityChicken)par1, par2, par3, par4, par5, par6);
   }
}
