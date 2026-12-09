package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSpider extends RenderLiving {
   private static final ResourceLocation spiderEyesTextures = new ResourceLocation("textures/entity/spider_eyes.png");
   private static final ResourceLocation spiderTextures = new ResourceLocation("textures/entity/spider/spider.png");

   public RenderSpider() {
      super(new ModelSpider(), 1.0F);
      this.setRenderPassModel(new ModelSpider());
   }

   public float getDeathMaxRotation(EntitySpider par1) {
      return (float)180;
   }

   public int shouldRenderPass(EntitySpider par1, int par2, float par3) {
      if (par2 != 0) {
         return -1;
      } else {
         this.bindTexture(spiderEyesTextures);
         GL11.glEnable(3042);
         GL11.glDisable(3008);
         HudCache.glBlendFunc(1, 1);
         if (par1.isInvisible()) {
            GL11.glDepthMask(false);
         } else {
            GL11.glDepthMask(true);
         }

         char var4 = '\uf0f0';
         int var5 = var4 % 65536;
         int var6 = var4 / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var5 / 1.0F, (float)var6 / 1.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         return 1;
      }
   }

   public ResourceLocation getEntityTexture(EntitySpider par1) {
      return spiderTextures;
   }

   @Override
   public float getDeathMaxRotation(EntityLivingBase par1) {
      return this.getDeathMaxRotation((EntitySpider)par1);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntitySpider)par1, par2, par3);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntitySpider)par1);
   }
}
