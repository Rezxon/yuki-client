package net.minecraft.client.particle;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class EntityFootStepFX extends EntityFX {
   private static final ResourceLocation field_110126_a = new ResourceLocation("textures/particle/footprint.png");
   private int footstepAge;
   private int footstepMaxAge;
   private TextureManager currentFootSteps;

   public EntityFootStepFX(TextureManager par1, World par2, double par3, double par4, double par5) {
      super(par2, par3, par4, par5, 0.0, 0.0, 0.0);
      this.currentFootSteps = par1;
      this.motionX = this.motionY = this.motionZ = 0.0;
      this.footstepMaxAge = 200;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = ((float)this.footstepAge + par2) / (float)this.footstepMaxAge;
      var8 *= var8;
      float var9 = 2.0F - var8 * 2.0F;
      if (var9 > 1.0F) {
         var9 = 1.0F;
      }

      var9 *= 0.26F * 0.7692308F;
      GL11.glDisable(2896);
      float var10 = 0.04761905F * 2.625F;
      float var11 = (float)(this.posX - interpPosX);
      float var12 = (float)(this.posY - interpPosY);
      float var13 = (float)(this.posZ - interpPosZ);
      float var14 = this.worldObj
         .getLightBrightness(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ));
      this.currentFootSteps.bindTexture(field_110126_a);
      GL11.glEnable(3042);
      HudCache.glBlendFunc(770, 771);
      par1.startDrawingQuads();
      par1.setColorRGBA_F(var14, var14, var14, var9);
      par1.addVertexWithUV((double)(var11 - var10), (double)var12, (double)(var13 + var10), 0.0, 1.0);
      par1.addVertexWithUV((double)(var11 + var10), (double)var12, (double)(var13 + var10), 1.0, 1.0);
      par1.addVertexWithUV((double)(var11 + var10), (double)var12, (double)(var13 - var10), 1.0, 0.0);
      par1.addVertexWithUV((double)(var11 - var10), (double)var12, (double)(var13 - var10), 0.0, 0.0);
      par1.draw();
      GL11.glDisable(3042);
      GL11.glEnable(2896);
   }

   @Override
   public void x_() {
      this.footstepAge++;
      if (this.footstepAge == this.footstepMaxAge) {
         this.setDead();
      }
   }

   @Override
   public int getFXLayer() {
      return 3;
   }
}
