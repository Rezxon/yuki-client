package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.util.ResourceLocation;

public class RenderPig extends RenderLiving {
   private static final ResourceLocation saddledPigTextures = new ResourceLocation("textures/entity/pig/pig_saddle.png");
   private static final ResourceLocation pigTextures = new ResourceLocation("textures/entity/pig/pig.png");

   public RenderPig(ModelBase par1, ModelBase par2, float par3) {
      super(par1, par3);
      this.setRenderPassModel(par2);
   }

   public int shouldRenderPass(EntityPig par1, int par2, float par3) {
      if (par2 == 0 && par1.getSaddled()) {
         this.bindTexture(saddledPigTextures);
         return 1;
      } else {
         return -1;
      }
   }

   public ResourceLocation getEntityTexture(EntityPig par1) {
      return pigTextures;
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityPig)par1, par2, par3);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityPig)par1);
   }
}
