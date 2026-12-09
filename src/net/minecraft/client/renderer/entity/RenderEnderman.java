package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.model.ModelEnderman;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderEnderman extends RenderLiving {
   private static final ResourceLocation endermanEyesTexture = new ResourceLocation("textures/entity/enderman/enderman_eyes.png");
   private static final ResourceLocation endermanTextures = new ResourceLocation("textures/entity/enderman/enderman.png");
   private ModelEnderman endermanModel;
   private Random rnd = new Random();

   public RenderEnderman() {
      super(new ModelEnderman(), 0.05681818F * 8.8F);
      this.endermanModel = (ModelEnderman)super.mainModel;
      this.setRenderPassModel(this.endermanModel);
   }

   public void doRender(EntityEnderman par1, double par2, double par3, double par4, float par5, float par6) {
      this.endermanModel.isCarrying = par1.getCarriedBlock().getMaterial() != Material.air;
      this.endermanModel.isAttacking = par1.isScreaming();
      if (par1.isScreaming()) {
         double var10 = 0.125 * 0.16;
         par2 += this.rnd.nextGaussian() * var10;
         par4 += this.rnd.nextGaussian() * var10;
      }

      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityEnderman par1) {
      return endermanTextures;
   }

   public void renderEquippedItems(EntityEnderman par1, float par2) {
      super.renderEquippedItems(par1, par2);
      if (par1.getCarriedBlock().getMaterial() != Material.air) {
         GL11.glEnable(32826);
         GL11.glPushMatrix();
         float var3 = 0.72413796F * 0.6904762F;
         GL11.glTranslatef(0.0F, 1.8245193F * 0.3768116F, 0.47916666F * -1.5652174F);
         var3 *= 1.0F;
         GL11.glRotatef((float)20, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(-var3, -var3, var3);
         int var4 = par1.getBrightnessForRender(par2);
         int var5 = var4 % 65536;
         int var6 = var4 / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var5 / 1.0F, (float)var6 / 1.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.bindTexture(TextureMap.locationBlocksTexture);
         this.field_147909_c.renderBlockAsItem(par1.getCarriedBlock(), par1.getCarryingData(), 1.0F);
         GL11.glPopMatrix();
         GL11.glDisable(32826);
      }
   }

   public int shouldRenderPass(EntityEnderman par1, int par2, float par3) {
      if (par2 != 0) {
         return -1;
      } else {
         this.bindTexture(endermanEyesTexture);
         float var4 = 1.0F;
         GL11.glEnable(3042);
         GL11.glDisable(3008);
         HudCache.glBlendFunc(1, 1);
         GL11.glDisable(2896);
         if (par1.isInvisible()) {
            GL11.glDepthMask(false);
         } else {
            GL11.glDepthMask(true);
         }

         char var5 = '\uf0f0';
         int var6 = var5 % 65536;
         int var7 = var5 / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var6 / 1.0F, (float)var7 / 1.0F);
         GL11.glEnable(2896);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, var4);
         return 1;
      }
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityEnderman)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityEnderman)par1, par2, par3);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntityEnderman)par1, par2);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityEnderman)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityEnderman)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityEnderman)par1, par2, par3, par4, par5, par6);
   }
}
