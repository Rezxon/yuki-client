package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderBat extends RenderLiving {
   private static final ResourceLocation batTextures = new ResourceLocation("textures/entity/bat.png");
   private int renderedBatSize = ((ModelBat)this.mainModel).getBatSize();

   public RenderBat() {
      super(new ModelBat(), 1.0F * 0.25F);
   }

   public void doRender(EntityBat par1, double par2, double par3, double par4, float par5, float par6) {
      int var10 = ((ModelBat)this.mainModel).getBatSize();
      if (var10 != this.renderedBatSize) {
         this.renderedBatSize = var10;
         this.mainModel = new ModelBat();
      }

      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityBat par1) {
      return batTextures;
   }

   public void preRenderCallback(EntityBat par1, float par2) {
      GL11.glScalef(0.29166666F * 1.2F, 0.35760868F * 0.9787234F, 0.32558137F * 1.075F);
   }

   public void renderLivingAt(EntityBat par1, double par2, double par3, double par4) {
      super.renderLivingAt(par1, par2, par3, par4);
   }

   public void rotateCorpse(EntityBat par1, float par2, float par3, float par4) {
      if (!par1.getIsBatHanging()) {
         GL11.glTranslatef(0.0F, MathHelper.cos(par2 * 0.20250002F * 1.4814814F) * 0.010309279F * 9.7F, 0.0F);
      } else {
         GL11.glTranslatef(0.0F, 0.90804595F * -0.110126585F, 0.0F);
      }

      super.rotateCorpse(par1, par2, par3, par4);
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityBat)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityBat)par1, par2);
   }

   @Override
   public void rotateCorpse(EntityLivingBase par1, float par2, float par3, float par4) {
      this.rotateCorpse((EntityBat)par1, par2, par3, par4);
   }

   @Override
   public void renderLivingAt(EntityLivingBase par1, double par2, double par3, double par4) {
      this.renderLivingAt((EntityBat)par1, par2, par3, par4);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityBat)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityBat)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityBat)par1, par2, par3, par4, par5, par6);
   }
}
