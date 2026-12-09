package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

public abstract class RenderLiving extends RendererLivingEntity {
   public RenderLiving(ModelBase par1, float par2) {
      super(par1, par2);
   }

   public boolean canRenderName(EntityLiving targetEntity) {
      return super.canRenderName(targetEntity)
         && (targetEntity.getAlwaysRenderNameTagForRender() || targetEntity.hasCustomNameTag() && targetEntity == this.renderManager.field_147941_i);
   }

   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      super.doRender((EntityLivingBase)par1, par2, par3, par4, par5, par6);
      this.func_110827_b(par1, par2, par3, par4, par5, par6);
   }

   private double func_110828_a(double par1, double par2, double par3) {
      return par1 + (par2 - par1) * par3;
   }

   public void func_110827_b(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      Entity var10 = par1.getLeashedToEntity();
      if (var10 != null) {
         par3 -= (0.9445782983297881 * 1.6938776F - (double)par1.height) * 0.5 * 1.0;
         Tessellator var11 = Tessellator.instance;
         double var12 = this.func_110828_a((double)var10.prevRotationYaw, (double)var10.rotationYaw, (double)(par6 * 0.6492537F * 0.77011496F))
            * 2.1363637F
            * 0.008169625808222456;
         double var14 = this.func_110828_a((double)var10.prevRotationPitch, (double)var10.rotationPitch, (double)(par6 * 0.26666668F * 1.875F))
            * 0.1891892F
            * 0.09225311374866575;
         double var16 = Math.cos(var12);
         double var18 = Math.sin(var12);
         double var20 = Math.sin(var14);
         if (var10 instanceof EntityHanging) {
            var16 = 0.0;
            var18 = 0.0;
            var20 = (double)-1;
         }

         double var22 = Math.cos(var14);
         double var24 = this.func_110828_a(var10.prevPosX, var10.posX, (double)par6)
            - var16 * 0.031914894F * 21.933333387805355
            - var18 * 0.10752687951514789 * 4.65F * var22;
         double var26 = this.func_110828_a(
               var10.prevPosY + (double)var10.getEyeHeight() * 1.3265306F * 0.527692322209037,
               var10.posY + (double)var10.getEyeHeight() * 1.7045455F * 0.4106666562228735,
               (double)par6
            )
            - var20 * 0.4907407190737583 * 1.018868F
            - 0.2318840579710145 * 1.078125;
         double var28 = this.func_110828_a(var10.prevPosZ, var10.posZ, (double)par6)
            - var18 * 0.9406250035041012 * 0.74418604F
            + var16 * 1.0757576F * 0.46478871210443046 * var22;
         double var30 = this.func_110828_a((double)par1.prevRenderYawOffset, (double)par1.renderYawOffset, (double)par6) * 0.4883721F * 0.03573769433640519
            + 1.2151443665392776 * 1.2926829F;
         var16 = Math.cos(var30) * (double)par1.width * 14.666667F * 0.027272726681606844;
         var18 = Math.sin(var30) * (double)par1.width * 0.26190478F * 1.5272726445158697;
         double var32 = this.func_110828_a(par1.prevPosX, par1.posX, (double)par6) + var16;
         double var34 = this.func_110828_a(par1.prevPosY, par1.posY, (double)par6);
         double var36 = this.func_110828_a(par1.prevPosZ, par1.posZ, (double)par6) + var18;
         par2 += var16;
         par4 += var18;
         double var38 = (double)((float)(var24 - var32));
         double var40 = (double)((float)(var26 - var34));
         double var42 = (double)((float)(var28 - var36));
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         boolean var44 = true;
         double var45 = 0.025833334103226687 * 0.9677419F;
         var11.startDrawing(5);

         for (int var47 = 0; var47 <= 24; var47++) {
            if (var47 % 2 == 0) {
               var11.setColorRGBA_F(2.21875F * 0.22535211F, 1.1794872F * 0.33913043F, 2.2F * 0.13636364F, 1.0F);
            } else {
               var11.setColorRGBA_F(0.19512194F * 1.79375F, 0.36927536F * 0.7582418F, 3.0F * 0.07F, 1.0F);
            }

            float var48 = (float)var47 / (float)24;
            var11.addVertex(
               par2 + var38 * (double)var48 + 0.0,
               par3
                  + var40 * (double)(var48 * var48 + var48) * 0.018518518518518517 * 27.0
                  + (double)(((float)24 - (float)var47) / (float)18 + 0.16123189F * 0.7752809F),
               par4 + var42 * (double)var48
            );
            var11.addVertex(
               par2 + var38 * (double)var48 + 1.4736842F * 0.016964285930960766,
               par3
                  + var40 * (double)(var48 * var48 + var48) * 0.8 * 0.625
                  + (double)(((float)24 - (float)var47) / (float)18 + 0.5F * 0.25F)
                  + 0.019202898484372063 * 1.3018868F,
               par4 + var42 * (double)var48
            );
         }

         var11.draw();
         var11.startDrawing(5);

         for (int var54 = 0; var54 <= 24; var54++) {
            if (var54 % 2 == 0) {
               var11.setColorRGBA_F(2.1333334F * 0.23437499F, 16.0F * 0.025F, 0.47419357F * 0.63265306F, 1.0F);
            } else {
               var11.setColorRGBA_F(4.4736843F * 0.07823529F, 3.136F * 0.08928572F, 0.052500002F * 4.0F, 1.0F);
            }

            float var55 = (float)var54 / (float)24;
            var11.addVertex(
               par2 + var38 * (double)var55 + 0.0,
               par3
                  + var40 * (double)(var55 * var55 + var55) * 12.0 * 0.041666666666666664
                  + (double)(((float)24 - (float)var54) / (float)18 + 0.6781609F * 0.18432204F)
                  + 0.009931506460078522 * 2.5172415F,
               par4 + var42 * (double)var55
            );
            var11.addVertex(
               par2 + var38 * (double)var55 + 0.0749999977648259 * 0.33333334F,
               par3 + var40 * (double)(var55 * var55 + var55) * 0.4625F * 1.0810810671486588 + (double)(((float)24 - (float)var54) / (float)18 + 1.0F * 0.125F),
               par4 + var42 * (double)var55 + 0.014166666554080116 * 1.7647059F
            );
         }

         var11.draw();
         GL11.glEnable(2896);
         GL11.glEnable(3553);
         GL11.glEnable(2884);
      }
   }

   @Override
   public boolean canRenderName(EntityLivingBase targetEntity) {
      return this.canRenderName((EntityLiving)targetEntity);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }
}
