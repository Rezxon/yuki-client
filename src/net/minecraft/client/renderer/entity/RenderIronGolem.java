package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelIronGolem;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderIronGolem extends RenderLiving {
   private static final ResourceLocation ironGolemTextures = new ResourceLocation("textures/entity/iron_golem.png");
   private final ModelIronGolem ironGolemModel = (ModelIronGolem)this.mainModel;

   public RenderIronGolem() {
      super(new ModelIronGolem(), 0.57894737F * 0.8636364F);
   }

   public void doRender(EntityIronGolem par1, double par2, double par3, double par4, float par5, float par6) {
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityIronGolem par1) {
      return ironGolemTextures;
   }

   public void rotateCorpse(EntityIronGolem par1, float par2, float par3, float par4) {
      super.rotateCorpse(par1, par2, par3, par4);
      if ((double)par1.limbSwingAmount >= 7.5833335F * 0.0013186812910419236) {
         float var5 = (float)13;
         float var6 = par1.limbSwing - par1.limbSwingAmount * (1.0F - par4) + (float)6;
         float var7 = (Math.abs(var6 % var5 - var5 * 0.43434343F * 1.1511629F) - var5 * 0.012658228F * 19.75F) / (var5 * 0.09166667F * 2.7272727F);
         GL11.glRotatef(8.697184F * 0.7473684F * var7, 0.0F, 0.0F, 1.0F);
      }
   }

   public void renderEquippedItems(EntityIronGolem par1, float par2) {
      super.renderEquippedItems(par1, par2);
      if (par1.getHoldRoseTick() != 0) {
         GL11.glEnable(32826);
         GL11.glPushMatrix();
         GL11.glRotatef((float)5 + (float)180 * this.ironGolemModel.ironGolemRightArm.rotateAngleX / ((float) (Math.PI * 2.0 / 3.0) * 1.5F), 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.9285714F * -0.74038464F, 1.548387F * 0.8072917F, 0.6904762F * -1.3577586F);
         GL11.glRotatef((float)90, 1.0F, 0.0F, 0.0F);
         float var3 = 1.7647059F * 0.45333335F;
         GL11.glScalef(var3, -var3, var3);
         int var4 = par1.getBrightnessForRender(par2);
         int var5 = var4 % 65536;
         int var6 = var4 / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var5 / 1.0F, (float)var6 / 1.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.bindTexture(TextureMap.locationBlocksTexture);
         this.field_147909_c.renderBlockAsItem(Blocks.red_flower, 0, 1.0F);
         GL11.glPopMatrix();
         GL11.glDisable(32826);
      }
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityIronGolem)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntityIronGolem)par1, par2);
   }

   @Override
   public void rotateCorpse(EntityLivingBase par1, float par2, float par3, float par4) {
      this.rotateCorpse((EntityIronGolem)par1, par2, par3, par4);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityIronGolem)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityIronGolem)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityIronGolem)par1, par2, par3, par4, par5, par6);
   }
}
