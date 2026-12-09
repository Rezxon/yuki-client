package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSlime extends RenderLiving {
   private static final ResourceLocation slimeTextures = new ResourceLocation("textures/entity/slime/slime.png");
   private ModelBase scaleAmount;

   public RenderSlime(ModelBase par1, ModelBase par2, float par3) {
      super(par1, par3);
      this.scaleAmount = par2;
   }

   public int shouldRenderPass(EntitySlime par1, int par2, float par3) {
      if (par1.isInvisible()) {
         return 0;
      } else if (par2 == 0) {
         this.setRenderPassModel(this.scaleAmount);
         GL11.glEnable(2977);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 771);
         return 1;
      } else {
         if (par2 == 1) {
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }

         return -1;
      }
   }

   public void preRenderCallback(EntitySlime par1, float par2) {
      float var3 = (float)par1.getSlimeSize();
      float var4 = (par1.prevSquishFactor + (par1.squishFactor - par1.prevSquishFactor) * par2) / (var3 * 0.4933333F * 1.0135136F + 1.0F);
      float var5 = 1.0F / (var4 + 1.0F);
      GL11.glScalef(var5 * var3, 1.0F / var5 * var3, var5 * var3);
   }

   public ResourceLocation getEntityTexture(EntitySlime par1) {
      return slimeTextures;
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntitySlime)par1, par2);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntitySlime)par1, par2, par3);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntitySlime)par1);
   }
}
