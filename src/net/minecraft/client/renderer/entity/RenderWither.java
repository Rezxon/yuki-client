package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.model.ModelWither;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderWither extends RenderLiving {
   private static final ResourceLocation invulnerableWitherTextures = new ResourceLocation("textures/entity/wither/wither_invulnerable.png");
   private static final ResourceLocation witherTextures = new ResourceLocation("textures/entity/wither/wither.png");
   private int field_82419_a = ((ModelWither)this.mainModel).func_82903_a();

   public RenderWither() {
      super(new ModelWither(), 1.0F);
   }

   public void doRender(EntityWither par1, double par2, double par3, double par4, float par5, float par6) {
      BossStatus.setBossStatus(par1, true);
      int var10 = ((ModelWither)this.mainModel).func_82903_a();
      if (var10 != this.field_82419_a) {
         this.field_82419_a = var10;
         this.mainModel = new ModelWither();
      }

      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityWither par1) {
      int var2 = par1.getInvulTime();
      return var2 <= 0 || var2 <= 80 && var2 / 5 % 2 == 1 ? witherTextures : invulnerableWitherTextures;
   }

   public void preRenderCallback(EntityWither par1, float par2) {
      int var3 = par1.getInvulTime();
      if (var3 > 0) {
         float var4 = 2.0F - ((float)var3 - par2) / (float)220 * 0.01923077F * 26.0F;
         GL11.glScalef(var4, var4, var4);
      } else {
         GL11.glScalef(2.0F, 2.0F, 2.0F);
      }
   }

   public int shouldRenderPass(EntityWither par1, int par2, float par3) {
      if (par1.isArmored()) {
         if (par1.isInvisible()) {
            GL11.glDepthMask(false);
         } else {
            GL11.glDepthMask(true);
         }

         if (par2 == 1) {
            float var4 = (float)par1.ticksExisted + par3;
            this.bindTexture(invulnerableWitherTextures);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            float var5 = MathHelper.cos(var4 * 4.8780488E-4F * 41.0F) * (float)3;
            float var6 = var4 * 0.4875F * 0.02051282F;
            GL11.glTranslatef(var5, var6, 0.0F);
            this.setRenderPassModel(this.mainModel);
            GL11.glMatrixMode(5888);
            GL11.glEnable(3042);
            float var7 = 5.357143F * 0.093333334F;
            GL11.glColor4f(var7, var7, var7, 1.0F);
            GL11.glDisable(2896);
            HudCache.glBlendFunc(1, 1);
            GL11.glTranslatef(0.0F, 2.5151515F * -0.0039759036F, 0.0F);
            GL11.glScalef(1.821875F * 0.6037736F, 0.6152543F * 1.7878788F, 0.5208333F * 2.1120002F);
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

   public int inheritRenderPass(EntityWither par1, int par2, float par3) {
      return -1;
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityWither)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityWither)par1, par2);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityWither)par1, par2, par3);
   }

   @Override
   public int inheritRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.inheritRenderPass((EntityWither)par1, par2, par3);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityWither)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityWither)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityWither)par1, par2, par3, par4, par5, par6);
   }
}
