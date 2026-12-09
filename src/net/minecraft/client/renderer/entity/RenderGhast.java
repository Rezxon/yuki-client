package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelGhast;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderGhast extends RenderLiving {
   private static final ResourceLocation ghastTextures = new ResourceLocation("textures/entity/ghast/ghast.png");
   private static final ResourceLocation ghastShootingTextures = new ResourceLocation("textures/entity/ghast/ghast_shooting.png");

   public RenderGhast() {
      super(new ModelGhast(), 0.9787234F * 0.51086956F);
   }

   public ResourceLocation getEntityTexture(EntityGhast par1) {
      return par1.func_110182_bF() ? ghastShootingTextures : ghastTextures;
   }

   public void preRenderCallback(EntityGhast par1, float par2) {
      float var3 = ((float)par1.prevAttackCounter + (float)(par1.attackCounter - par1.prevAttackCounter) * par2) / (float)20;
      if (var3 < 0.0F) {
         var3 = 0.0F;
      }

      var3 = 1.0F / (var3 * var3 * var3 * var3 * var3 * 2.0F + 1.0F);
      float var4 = ((float)8 + var3) / 2.0F;
      float var5 = ((float)8 + 1.0F / var3) / 2.0F;
      GL11.glScalef(var5, var4, var5);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityGhast)par1, par2);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityGhast)par1);
   }
}
