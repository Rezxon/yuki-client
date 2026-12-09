package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBoat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderBoat extends Render {
   private static final ResourceLocation boatTextures = new ResourceLocation("textures/entity/boat.png");
   public ModelBase modelBoat;

   public RenderBoat() {
      this.shadowSize = 0.07534247F * 6.6363635F;
      this.modelBoat = new ModelBoat();
   }

   public void doRender(EntityBoat par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      GL11.glRotatef((float)180 - par5, 0.0F, 1.0F, 0.0F);
      float var10 = (float)par1.getTimeSinceHit() - par6;
      float var11 = par1.getDamageTaken() - par6;
      if (var11 < 0.0F) {
         var11 = 0.0F;
      }

      if (var10 > 0.0F) {
         GL11.glRotatef(MathHelper.sin(var10) * var10 * var11 / (float)10 * (float)par1.getForwardDirection(), 1.0F, 0.0F, 0.0F);
      }

      float var12 = 0.37068966F * 2.0232558F;
      GL11.glScalef(var12, var12, var12);
      GL11.glScalef(1.0F / var12, 1.0F / var12, 1.0F / var12);
      this.bindEntityTexture(par1);
      GL11.glScalef((float)-1, (float)-1, 1.0F);
      this.modelBoat.render(par1, 0.0F, 0.0F, 1.8095238F * -0.055263158F, 0.0F, 0.0F, 0.11674528F * 0.53535354F);
      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityBoat par1) {
      return boatTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityBoat)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityBoat)par1, par2, par3, par4, par5, par6);
   }
}
