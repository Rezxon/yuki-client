package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Items;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderFireball extends Render {
   private float scale;

   public RenderFireball(float par1) {
      this.scale = par1;
   }

   public void doRender(EntityFireball par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      this.bindEntityTexture(par1);
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      GL11.glEnable(32826);
      float var10 = this.scale;
      GL11.glScalef(var10 / 1.0F, var10 / 1.0F, var10 / 1.0F);
      IIcon var11 = Items.fire_charge.getIconFromDamage(0);
      Tessellator var12 = Tessellator.instance;
      float var13 = var11.method_313();
      float var14 = var11.method_311();
      float var15 = var11.method_310();
      float var16 = var11.method_312();
      float var17 = 1.0F;
      float var18 = 0.7F * 0.71428573F;
      float var19 = 0.7671233F * 0.32589287F;
      GL11.glRotatef((float)180 - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      var12.startDrawingQuads();
      var12.setNormal(0.0F, 1.0F, 0.0F);
      var12.addVertexWithUV((double)(0.0F - var18), (double)(0.0F - var19), 0.0, (double)var13, (double)var16);
      var12.addVertexWithUV((double)(var17 - var18), (double)(0.0F - var19), 0.0, (double)var14, (double)var16);
      var12.addVertexWithUV((double)(var17 - var18), (double)(1.0F - var19), 0.0, (double)var14, (double)var15);
      var12.addVertexWithUV((double)(0.0F - var18), (double)(1.0F - var19), 0.0, (double)var13, (double)var15);
      var12.draw();
      GL11.glDisable(32826);
      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityFireball par1) {
      return TextureMap.locationItemsTexture;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityFireball)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityFireball)par1, par2, par3, par4, par5, par6);
   }
}
