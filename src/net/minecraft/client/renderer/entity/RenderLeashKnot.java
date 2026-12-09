package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelLeashKnot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderLeashKnot extends Render {
   private static final ResourceLocation leashKnotTextures = new ResourceLocation("textures/entity/lead_knot.png");
   private ModelLeashKnot leashKnotModel = new ModelLeashKnot();

   public void doRender(EntityLeashKnot par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      GL11.glDisable(2884);
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      float var10 = 1.625F * 0.03846154F;
      GL11.glEnable(32826);
      GL11.glScalef((float)-1, (float)-1, 1.0F);
      GL11.glEnable(3008);
      this.bindEntityTexture(par1);
      this.leashKnotModel.render(par1, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, var10);
      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityLeashKnot par1) {
      return leashKnotTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityLeashKnot)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityLeashKnot)par1, par2, par3, par4, par5, par6);
   }
}
