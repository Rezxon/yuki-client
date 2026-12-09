package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelCreeper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCreeper extends RenderLiving {
   private static final ResourceLocation armoredCreeperTextures = new ResourceLocation("textures/entity/creeper/creeper_armor.png");
   private static final ResourceLocation creeperTextures = new ResourceLocation("textures/entity/creeper/creeper.png");
   private ModelBase creeperModel = new ModelCreeper(2.0F);

   public RenderCreeper() {
      super(new ModelCreeper(), 0.6458334F * 0.7741935F);
   }

   public void preRenderCallback(EntityCreeper par1, float par2) {
      float var3 = par1.getCreeperFlashIntensity(par2);
      float var4 = 1.0F + MathHelper.sin(var3 * (float)100) * var3 * 3.1666667F * 0.0031578946F;
      if (var3 < 0.0F) {
         var3 = 0.0F;
      }

      if (var3 > 1.0F) {
         var3 = 1.0F;
      }

      var3 *= var3;
      var3 *= var3;
      float var5 = (1.0F + var3 * 1.3220339F * 0.3025641F) * var4;
      float var6 = (1.0F + var3 * 0.012820513F * 7.8F) / var4;
      GL11.glScalef(var5, var6, var5);
   }

   public int getColorMultiplier(EntityCreeper par1, float par2, float par3) {
      float var4 = par1.getCreeperFlashIntensity(par3);
      if ((int)(var4 * (float)10) % 2 == 0) {
         return 0;
      } else {
         int var5 = (int)(var4 * 4.047619F * 0.049411766F * (float)255);
         if (var5 < 0) {
            var5 = 0;
         }

         if (var5 > 255) {
            var5 = 255;
         }

         short var6 = 255;
         short var7 = 255;
         short var8 = 255;
         return var5 << 24 | var6 << 16 | var7 << 8 | var8;
      }
   }

   public int shouldRenderPass(EntityCreeper par1, int par2, float par3) {
      if (par1.getPowered()) {
         if (par1.isInvisible()) {
            GL11.glDepthMask(false);
         } else {
            GL11.glDepthMask(true);
         }

         if (par2 == 1) {
            float var4 = (float)par1.ticksExisted + par3;
            this.bindTexture(armoredCreeperTextures);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            float var5 = var4 * 2.4285715F * 0.0041176467F;
            float var6 = var4 * 0.0094444435F * 1.0588236F;
            GL11.glTranslatef(var5, var6, 0.0F);
            this.setRenderPassModel(this.creeperModel);
            GL11.glMatrixMode(5888);
            GL11.glEnable(3042);
            float var7 = 0.22058824F * 2.2666667F;
            GL11.glColor4f(var7, var7, var7, 1.0F);
            GL11.glDisable(2896);
            HudCache.glBlendFunc(1, 1);
            return 1;
         }

         if (par2 == 2) {
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5888);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
         }
      }

      return -1;
   }

   public int inheritRenderPass(EntityCreeper par1, int par2, float par3) {
      return -1;
   }

   public ResourceLocation getEntityTexture(EntityCreeper par1) {
      return creeperTextures;
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityCreeper)par1, par2);
   }

   @Override
   public int getColorMultiplier(EntityLivingBase par1, float par2, float par3) {
      return this.getColorMultiplier((EntityCreeper)par1, par2, par3);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityCreeper)par1, par2, par3);
   }

   @Override
   public int inheritRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.inheritRenderPass((EntityCreeper)par1, par2, par3);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityCreeper)par1);
   }
}
