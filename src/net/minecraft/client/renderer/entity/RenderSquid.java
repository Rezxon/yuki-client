package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSquid extends RenderLiving {
   private static final ResourceLocation squidTextures = new ResourceLocation("textures/entity/squid.png");

   public RenderSquid(ModelBase par1, float par2) {
      super(par1, par2);
   }

   public void doRender(EntitySquid par1, double par2, double par3, double par4, float par5, float par6) {
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntitySquid par1) {
      return squidTextures;
   }

   public void rotateCorpse(EntitySquid par1, float par2, float par3, float par4) {
      float var5 = par1.prevSquidPitch + (par1.squidPitch - par1.prevSquidPitch) * par4;
      float var6 = par1.prevSquidYaw + (par1.squidYaw - par1.prevSquidYaw) * par4;
      GL11.glTranslatef(0.0F, 0.6551724F * 0.7631579F, 0.0F);
      GL11.glRotatef((float)180 - par3, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(var5, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(var6, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.5F * -2.4F, 0.0F);
   }

   public float handleRotationFloat(EntitySquid par1, float par2) {
      return par1.lastTentacleAngle + (par1.tentacleAngle - par1.lastTentacleAngle) * par2;
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntitySquid)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public float handleRotationFloat(EntityLivingBase par1, float par2) {
      return this.handleRotationFloat((EntitySquid)par1, par2);
   }

   @Override
   public void rotateCorpse(EntityLivingBase par1, float par2, float par3, float par4) {
      this.rotateCorpse((EntitySquid)par1, par2, par3, par4);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntitySquid)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntitySquid)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntitySquid)par1, par2, par3, par4, par5, par6);
   }
}
