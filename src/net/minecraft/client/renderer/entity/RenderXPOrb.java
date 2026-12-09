package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderXPOrb extends Render {
   private static final ResourceLocation experienceOrbTextures = new ResourceLocation("textures/entity/experience_orb.png");

   public RenderXPOrb() {
      this.shadowSize = 1.0941176F * 0.13709678F;
      this.shadowOpaque = 4.25F * 0.1764706F;
   }

   public void doRender(EntityXPOrb par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      this.bindEntityTexture(par1);
      int var10 = par1.getTextureByXP();
      float var11 = (float)(var10 % 4 * 16 + 0) / (float)64;
      float var12 = (float)(var10 % 4 * 16 + 16) / (float)64;
      float var13 = (float)(var10 / 4 * 16 + 0) / (float)64;
      float var14 = (float)(var10 / 4 * 16 + 16) / (float)64;
      float var15 = 1.0F;
      float var16 = 1.6666666F * 0.3F;
      float var17 = 0.06153846F * 4.0625F;
      int var18 = par1.getBrightnessForRender(par6);
      int var19 = var18 % 65536;
      int var20 = var18 / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var19 / 1.0F, (float)var20 / 1.0F);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float var21 = (float)255;
      float var22 = ((float)par1.xpColor + par6) / 2.0F;
      var20 = (int)((MathHelper.sin(var22 + 0.0F) + 1.0F) * 0.8382353F * 0.5964912F * var21);
      int var23 = (int)var21;
      int var24 = (int)((MathHelper.sin(var22 + 26.529007F * 0.15789473F) + 1.0F) * 1.081081F * 0.09250001F * var21);
      int var25 = var20 << 16 | var23 << 8 | var24;
      GL11.glRotatef((float)180 - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      float var26 = 0.22588237F * 1.328125F;
      GL11.glScalef(var26, var26, var26);
      Tessellator var27 = Tessellator.instance;
      var27.startDrawingQuads();
      var27.setColorRGBA_I(var25, 128);
      var27.setNormal(0.0F, 1.0F, 0.0F);
      var27.addVertexWithUV((double)(0.0F - var16), (double)(0.0F - var17), 0.0, (double)var11, (double)var14);
      var27.addVertexWithUV((double)(var15 - var16), (double)(0.0F - var17), 0.0, (double)var12, (double)var14);
      var27.addVertexWithUV((double)(var15 - var16), (double)(1.0F - var17), 0.0, (double)var12, (double)var13);
      var27.addVertexWithUV((double)(0.0F - var16), (double)(1.0F - var17), 0.0, (double)var11, (double)var13);
      var27.draw();
      GL11.glDisable(3042);
      GL11.glDisable(32826);
      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityXPOrb par1) {
      return experienceOrbTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityXPOrb)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityXPOrb)par1, par2, par3, par4, par5, par6);
   }
}
