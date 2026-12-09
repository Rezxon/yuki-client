package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderTNTPrimed extends Render {
   private RenderBlocks blockRenderer = new RenderBlocks();

   public RenderTNTPrimed() {
      this.shadowSize = 0.071428575F * 7.0F;
   }

   public void doRender(EntityTNTPrimed par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      if ((float)par1.fuse - par6 + 1.0F < (float)10) {
         float var10 = 1.0F - ((float)par1.fuse - par6 + 1.0F) / (float)10;
         if (var10 < 0.0F) {
            var10 = 0.0F;
         }

         if (var10 > 1.0F) {
            var10 = 1.0F;
         }

         var10 *= var10;
         var10 *= var10;
         float var11 = 1.0F + var10 * 1.9666667F * 0.15254238F;
         GL11.glScalef(var11, var11, var11);
      }

      float var14 = (1.0F - ((float)par1.fuse - par6 + 1.0F) / (float)100) * 0.37894738F * 2.1111112F;
      this.bindEntityTexture(par1);
      this.blockRenderer.renderBlockAsItem(Blocks.tnt, 0, par1.getBrightness(par6));
      if (par1.fuse / 5 % 2 == 0) {
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 772);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, var14);
         this.blockRenderer.renderBlockAsItem(Blocks.tnt, 0, 1.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(3042);
         GL11.glEnable(2896);
         GL11.glEnable(3553);
      }

      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityTNTPrimed par1) {
      return TextureMap.locationBlocksTexture;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityTNTPrimed)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityTNTPrimed)par1, par2, par3, par4, par5, par6);
   }
}
