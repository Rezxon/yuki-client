package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.model.ModelSkeletonHead;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderWitherSkull extends Render {
   private static final ResourceLocation invulnerableWitherTextures = new ResourceLocation("textures/entity/wither/wither_invulnerable.png");
   private static final ResourceLocation witherTextures = new ResourceLocation("textures/entity/wither/wither.png");
   private final ModelSkeletonHead skeletonHeadModel = new ModelSkeletonHead();

   private float func_82400_a(float par1, float par2, float par3) {
      float var4 = par2 - par1;

      while (var4 < (float)-180) {
         var4 += (float)360;
      }

      while (var4 >= (float)180) {
         var4 -= (float)360;
      }

      return par1 + par3 * var4;
   }

   public void doRender(EntityWitherSkull par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      GL11.glDisable(2884);
      float var10 = this.func_82400_a(par1.prevRotationYaw, par1.rotationYaw, par6);
      float var11 = par1.prevRotationPitch + (par1.rotationPitch - par1.prevRotationPitch) * par6;
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      float var12 = 13.0F * 0.0048076925F;
      GL11.glEnable(32826);
      GL11.glScalef((float)-1, (float)-1, 1.0F);
      GL11.glEnable(3008);
      this.bindEntityTexture(par1);
      this.skeletonHeadModel.render(par1, 0.0F, 0.0F, 0.0F, var10, var11, var12);
      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityWitherSkull par1) {
      return par1.isInvulnerable() ? invulnerableWitherTextures : witherTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityWitherSkull)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityWitherSkull)par1, par2, par3, par4, par5, par6);
   }
}
