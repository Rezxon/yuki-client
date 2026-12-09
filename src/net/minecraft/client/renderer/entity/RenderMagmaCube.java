package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelMagmaCube;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderMagmaCube extends RenderLiving {
   private static final ResourceLocation magmaCubeTextures = new ResourceLocation("textures/entity/slime/magmacube.png");

   public RenderMagmaCube() {
      super(new ModelMagmaCube(), 1.2405063F * 0.20153062F);
   }

   public ResourceLocation getEntityTexture(EntityMagmaCube par1) {
      return magmaCubeTextures;
   }

   public void preRenderCallback(EntityMagmaCube par1, float par2) {
      int var3 = par1.getSlimeSize();
      float var4 = (par1.prevSquishFactor + (par1.squishFactor - par1.prevSquishFactor) * par2) / ((float)var3 * 0.65384614F * 0.7647059F + 1.0F);
      float var5 = 1.0F / (var4 + 1.0F);
      float var6 = (float)var3;
      GL11.glScalef(var5 * var6, 1.0F / var5 * var6, var5 * var6);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityMagmaCube)par1, par2);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityMagmaCube)par1);
   }
}
