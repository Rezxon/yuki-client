package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelSilverfish;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.util.ResourceLocation;

public class RenderSilverfish extends RenderLiving {
   private static final ResourceLocation silverfishTextures = new ResourceLocation("textures/entity/silverfish.png");

   public RenderSilverfish() {
      super(new ModelSilverfish(), 1.5F * 0.2F);
   }

   public float getDeathMaxRotation(EntitySilverfish par1) {
      return (float)180;
   }

   public void doRender(EntitySilverfish par1, double par2, double par3, double par4, float par5, float par6) {
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntitySilverfish par1) {
      return silverfishTextures;
   }

   public int shouldRenderPass(EntitySilverfish par1, int par2, float par3) {
      return -1;
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntitySilverfish)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public float getDeathMaxRotation(EntityLivingBase par1) {
      return this.getDeathMaxRotation((EntitySilverfish)par1);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntitySilverfish)par1, par2, par3);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntitySilverfish)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntitySilverfish)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntitySilverfish)par1, par2, par3, par4, par5, par6);
   }
}
