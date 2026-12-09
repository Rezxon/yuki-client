package net.minecraft.client.renderer.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCaveSpider extends RenderSpider {
   private static final ResourceLocation caveSpiderTextures = new ResourceLocation("textures/entity/spider/cave_spider.png");

   public RenderCaveSpider() {
      this.shadowSize *= 1.0795455F * 0.648421F;
   }

   public void preRenderCallback(EntityCaveSpider par1, float par2) {
      GL11.glScalef(0.41414142F * 1.6902438F, 0.2625F * 2.6666667F, 0.6515151F * 1.0744187F);
   }

   public ResourceLocation getEntityTexture(EntityCaveSpider par1) {
      return caveSpiderTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(EntitySpider par1) {
      return this.getEntityTexture((EntityCaveSpider)par1);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityCaveSpider)par1, par2);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityCaveSpider)par1);
   }
}
