package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSkeleton extends RenderBiped {
   private static final ResourceLocation skeletonTextures = new ResourceLocation("textures/entity/skeleton/skeleton.png");
   private static final ResourceLocation witherSkeletonTextures = new ResourceLocation("textures/entity/skeleton/wither_skeleton.png");

   public RenderSkeleton() {
      super(new ModelSkeleton(), 0.20886075F * 2.3939395F);
   }

   public void preRenderCallback(EntitySkeleton par1, float par2) {
      if (par1.getSkeletonType() == 1) {
         GL11.glScalef(1.4153848F * 0.84782606F, 0.77260274F * 1.5531915F, 1.2F * 1.0F);
      }
   }

   @Override
   public void func_82422_c() {
      GL11.glTranslatef(0.28448275F * 0.32954547F, 0.8484849F * 0.22098213F, 0.0F);
   }

   public ResourceLocation getEntityTexture(EntitySkeleton par1) {
      return par1.getSkeletonType() == 1 ? witherSkeletonTextures : skeletonTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(EntityLiving par1) {
      return this.getEntityTexture((EntitySkeleton)par1);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntitySkeleton)par1, par2);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntitySkeleton)par1);
   }
}
