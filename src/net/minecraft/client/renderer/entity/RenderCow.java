package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.util.ResourceLocation;

public class RenderCow extends RenderLiving {
   private static final ResourceLocation cowTextures = new ResourceLocation("textures/entity/cow/cow.png");

   public RenderCow(ModelBase par1, float par2) {
      super(par1, par2);
   }

   public ResourceLocation getEntityTexture(EntityCow par1) {
      return cowTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityCow)par1);
   }
}
