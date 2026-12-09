package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderGiantZombie extends RenderLiving {
   private static final ResourceLocation zombieTextures = new ResourceLocation("textures/entity/zombie/zombie.png");
   private float scale;

   public RenderGiantZombie(ModelBase par1, float par2, float par3) {
      super(par1, par2 * par3);
      this.scale = par3;
   }

   public void preRenderCallback(EntityGiantZombie par1, float par2) {
      GL11.glScalef(this.scale, this.scale, this.scale);
   }

   public ResourceLocation getEntityTexture(EntityGiantZombie par1) {
      return zombieTextures;
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityGiantZombie)par1, par2);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityGiantZombie)par1);
   }
}
