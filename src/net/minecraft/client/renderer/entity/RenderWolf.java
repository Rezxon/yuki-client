package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderWolf extends RenderLiving {
   private static final ResourceLocation wolfTextures = new ResourceLocation("textures/entity/wolf/wolf.png");
   private static final ResourceLocation tamedWolfTextures = new ResourceLocation("textures/entity/wolf/wolf_tame.png");
   private static final ResourceLocation anrgyWolfTextures = new ResourceLocation("textures/entity/wolf/wolf_angry.png");
   private static final ResourceLocation wolfCollarTextures = new ResourceLocation("textures/entity/wolf/wolf_collar.png");

   public RenderWolf(ModelBase par1, ModelBase par2, float par3) {
      super(par1, par3);
      this.setRenderPassModel(par2);
   }

   public float handleRotationFloat(EntityWolf par1, float par2) {
      return par1.getTailRotation();
   }

   public int shouldRenderPass(EntityWolf par1, int par2, float par3) {
      if (par2 == 0 && par1.isWolfWet()) {
         float var5 = par1.getBrightness(par3) * par1.getShadingWhileWet(par3);
         this.bindTexture(wolfTextures);
         GL11.glColor3f(var5, var5, var5);
         return 1;
      } else if (par2 == 1 && par1.isTamed()) {
         this.bindTexture(wolfCollarTextures);
         int var4 = par1.getCollarColor();
         GL11.glColor3f(EntitySheep.fleeceColorTable[var4][0], EntitySheep.fleeceColorTable[var4][1], EntitySheep.fleeceColorTable[var4][2]);
         return 1;
      } else {
         return -1;
      }
   }

   public ResourceLocation getEntityTexture(EntityWolf par1) {
      return par1.isTamed() ? tamedWolfTextures : (par1.isAngry() ? anrgyWolfTextures : wolfTextures);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityWolf)par1, par2, par3);
   }

   @Override
   public float handleRotationFloat(EntityLivingBase par1, float par2) {
      return this.handleRotationFloat((EntityWolf)par1, par2);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityWolf)par1);
   }
}
