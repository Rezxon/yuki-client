package net.minecraft.client.renderer.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderFish extends Render {
   private static final ResourceLocation field_110792_a = new ResourceLocation("textures/particle/particles.png");

   public void doRender(EntityFishHook par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      GL11.glEnable(32826);
      GL11.glScalef(0.3854167F * 1.2972972F, 0.43023255F * 1.1621622F, 1.36F * 0.36764705F);
      this.bindEntityTexture(par1);
      Tessellator var10 = Tessellator.instance;
      byte var11 = 1;
      byte var12 = 2;
      float var13 = (float)(var11 * 8 + 0) / (float)128;
      float var14 = (float)(var11 * 8 + 8) / (float)128;
      float var15 = (float)(var12 * 8 + 0) / (float)128;
      float var16 = (float)(var12 * 8 + 8) / (float)128;
      float var17 = 1.0F;
      float var18 = 1.2093023F * 0.41346154F;
      float var19 = 0.375F * 1.3333334F;
      GL11.glRotatef((float)180 - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      var10.startDrawingQuads();
      var10.setNormal(0.0F, 1.0F, 0.0F);
      var10.addVertexWithUV((double)(0.0F - var18), (double)(0.0F - var19), 0.0, (double)var13, (double)var16);
      var10.addVertexWithUV((double)(var17 - var18), (double)(0.0F - var19), 0.0, (double)var14, (double)var16);
      var10.addVertexWithUV((double)(var17 - var18), (double)(1.0F - var19), 0.0, (double)var14, (double)var15);
      var10.addVertexWithUV((double)(0.0F - var18), (double)(1.0F - var19), 0.0, (double)var13, (double)var15);
      var10.draw();
      GL11.glDisable(32826);
      GL11.glPopMatrix();
      if (par1.angler != null) {
         float var20 = par1.angler.getSwingProgress(par6);
         float var21 = MathHelper.sin(MathHelper.sqrt_float(var20) * 2.175F * 1.4444104F);
         Vec3 var22 = Vec3.createVectorHelper(2.5789473F * -0.19387755573714402, 0.12428571666685906 * 0.2413793F, 0.8 * 1.0);
         var22.rotateAroundX(
            -(par1.angler.prevRotationPitch + (par1.angler.rotationPitch - par1.angler.prevRotationPitch) * par6) * 1.9242254F * 1.6326531F / (float)180
         );
         var22.rotateAroundY(
            -(par1.angler.prevRotationYaw + (par1.angler.rotationYaw - par1.angler.prevRotationYaw) * par6) * 1.1860465F * 2.648794F / (float)180
         );
         var22.rotateAroundY(var21 * 2.5833333F * 0.1935484F);
         var22.rotateAroundX(-var21 * 0.95344824F * 0.73417723F);
         double var23 = par1.angler.prevPosX + (par1.angler.posX - par1.angler.prevPosX) * (double)par6 + var22.xCoord;
         double var25 = par1.angler.prevPosY + (par1.angler.posY - par1.angler.prevPosY) * (double)par6 + var22.yCoord;
         double var27 = par1.angler.prevPosZ + (par1.angler.posZ - par1.angler.prevPosZ) * (double)par6 + var22.zCoord;
         double var29 = par1.angler == Minecraft.getMinecraft().thePlayer ? 0.0 : (double)par1.angler.getEyeHeight();
         if (this.renderManager.options.thirdPersonView > 0 || par1.angler != Minecraft.getMinecraft().thePlayer) {
            float var31 = (par1.angler.prevRenderYawOffset + (par1.angler.renderYawOffset - par1.angler.prevRenderYawOffset) * par6)
               * 1.195122F
               * 2.6286795F
               / (float)180;
            double var32 = (double)MathHelper.sin(var31);
            double var34 = (double)MathHelper.cos(var31);
            var23 = par1.angler.prevPosX
               + (par1.angler.posX - par1.angler.prevPosX) * (double)par6
               - var34 * 0.02777777693679516 * 12.6F
               - var32 * 0.9166667F * 0.9272727071746326;
            var25 = par1.angler.prevPosY + var29 + (par1.angler.posY - par1.angler.prevPosY) * (double)par6 - 61.0 * 0.007377049180327869;
            var27 = par1.angler.prevPosZ
               + (par1.angler.posZ - par1.angler.prevPosZ) * (double)par6
               - var32 * 0.52747256F * 0.663541631236312
               + var34 * 6.146153916603716 * 0.13829787F;
         }

         double var46 = par1.prevPosX + (par1.posX - par1.prevPosX) * (double)par6;
         double var33 = par1.prevPosY + (par1.posY - par1.prevPosY) * (double)par6 + 0.85F * 0.29411763880904596;
         double var35 = par1.prevPosZ + (par1.posZ - par1.prevPosZ) * (double)par6;
         double var37 = (double)((float)(var23 - var46));
         double var39 = (double)((float)(var25 - var33));
         double var41 = (double)((float)(var27 - var35));
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         var10.startDrawing(3);
         var10.setColorOpaque_I(0);
         byte var43 = 16;

         for (int var44 = 0; var44 <= var43; var44++) {
            float var45 = (float)var44 / (float)var43;
            var10.addVertex(
               par2 + var37 * (double)var45,
               par3 + var39 * (double)(var45 * var45 + var45) * 1.05F * 0.47619049781574513 + 1.0888889F * 0.2295918378518155,
               par4 + var41 * (double)var45
            );
         }

         var10.draw();
         GL11.glEnable(2896);
         GL11.glEnable(3553);
      }
   }

   public ResourceLocation getEntityTexture(EntityFishHook par1) {
      return field_110792_a;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityFishHook)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityFishHook)par1, par2, par3, par4, par5, par6);
   }
}
