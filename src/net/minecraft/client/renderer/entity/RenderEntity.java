package net.minecraft.client.renderer.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderEntity extends Render {
   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      renderOffsetAABB(par1.boundingBox, par2 - par1.lastTickPosX, par3 - par1.lastTickPosY, par4 - par1.lastTickPosZ);
      GL11.glPopMatrix();
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return null;
   }
}
