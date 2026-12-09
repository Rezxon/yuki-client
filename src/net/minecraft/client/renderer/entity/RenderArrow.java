package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderArrow extends Render {
   private static final ResourceLocation arrowTextures = new ResourceLocation("textures/entity/arrow.png");

   public void doRender(EntityArrow par1, double par2, double par3, double par4, float par5, float par6) {
      this.bindEntityTexture(par1);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      GL11.glRotatef(par1.prevRotationYaw + (par1.rotationYaw - par1.prevRotationYaw) * par6 - (float)90, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(par1.prevRotationPitch + (par1.rotationPitch - par1.prevRotationPitch) * par6, 0.0F, 0.0F, 1.0F);
      Tessellator var10 = Tessellator.instance;
      byte var11 = 0;
      float var12 = 0.0F;
      float var13 = 0.43939397F * 1.137931F;
      float var14 = (float)(0 + var11 * 10) / (float)32;
      float var15 = (float)(5 + var11 * 10) / (float)32;
      float var16 = 0.0F;
      float var17 = 0.14476103F * 1.0793651F;
      float var18 = (float)(5 + var11 * 10) / (float)32;
      float var19 = (float)(10 + var11 * 10) / (float)32;
      float var20 = 0.978022F * 0.05751404F;
      GL11.glEnable(32826);
      float var21 = (float)par1.arrowShake - par6;
      if (var21 > 0.0F) {
         float var22 = -MathHelper.sin(var21 * (float)3) * var21;
         GL11.glRotatef(var22, 0.0F, 0.0F, 1.0F);
      }

      GL11.glRotatef((float)45, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(var20, var20, var20);
      GL11.glTranslatef((float)-4, 0.0F, 0.0F);
      GL11.glNormal3f(var20, 0.0F, 0.0F);
      var10.startDrawingQuads();
      var10.addVertexWithUV((double)-7, (double)-2, (double)-2, (double)var16, (double)var18);
      var10.addVertexWithUV((double)-7, (double)-2, (double)2, (double)var17, (double)var18);
      var10.addVertexWithUV((double)-7, (double)2, (double)2, (double)var17, (double)var19);
      var10.addVertexWithUV((double)-7, (double)2, (double)-2, (double)var16, (double)var19);
      var10.draw();
      GL11.glNormal3f(-var20, 0.0F, 0.0F);
      var10.startDrawingQuads();
      var10.addVertexWithUV((double)-7, (double)2, (double)-2, (double)var16, (double)var18);
      var10.addVertexWithUV((double)-7, (double)2, (double)2, (double)var17, (double)var18);
      var10.addVertexWithUV((double)-7, (double)-2, (double)2, (double)var17, (double)var19);
      var10.addVertexWithUV((double)-7, (double)-2, (double)-2, (double)var16, (double)var19);
      var10.draw();

      for (int var23 = 0; var23 < 4; var23++) {
         GL11.glRotatef((float)90, 1.0F, 0.0F, 0.0F);
         GL11.glNormal3f(0.0F, 0.0F, var20);
         var10.startDrawingQuads();
         var10.addVertexWithUV((double)-8, (double)-2, 0.0, (double)var12, (double)var14);
         var10.addVertexWithUV((double)8, (double)-2, 0.0, (double)var13, (double)var14);
         var10.addVertexWithUV((double)8, (double)2, 0.0, (double)var13, (double)var15);
         var10.addVertexWithUV((double)-8, (double)2, 0.0, (double)var12, (double)var15);
         var10.draw();
      }

      GL11.glDisable(32826);
      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityArrow par1) {
      return arrowTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityArrow)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityArrow)par1, par2, par3, par4, par5, par6);
   }
}
