package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class EntityBreakingFX extends EntityFX {
   public EntityBreakingFX(World par1, double par2, double par3, double par4, Item par5) {
      this(par1, par2, par3, par4, par5, 0);
   }

   public EntityBreakingFX(World par1, double par2, double par3, double par4, Item par5, int par6) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.setParticleIcon(par5.getIconFromDamage(par6));
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.particleGravity = Blocks.snow.blockParticleGravity;
      this.particleScale /= 2.0F;
   }

   public EntityBreakingFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, Item par8, int par9) {
      this(par1, par2, par3, par4, par8, par9);
      this.motionX *= 0.09423077322719023 * 1.0612245F;
      this.motionY *= 0.64044946F * 0.15614034683613032;
      this.motionZ *= 4.1578946F * 0.024050633995612483;
      this.motionX += par5;
      this.motionY += par6;
      this.motionZ += par7;
   }

   @Override
   public int getFXLayer() {
      return 2;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = ((float)this.particleTextureIndexX + this.particleTextureJitterX / (float)4) / (float)16;
      float var9 = var8 + 0.014221875F * 1.097561F;
      float var10 = ((float)this.particleTextureIndexY + this.particleTextureJitterY / (float)4) / (float)16;
      float var11 = var10 + 14.2F * 0.0010992518F;
      float var12 = 0.043661974F * 2.2903225F * this.particleScale;
      if (this.particleIcon != null) {
         var8 = this.particleIcon.getInterpolatedU((double)(this.particleTextureJitterX / (float)4 * (float)16));
         var9 = this.particleIcon.getInterpolatedU((double)((this.particleTextureJitterX + 1.0F) / (float)4 * (float)16));
         var10 = this.particleIcon.getInterpolatedV((double)(this.particleTextureJitterY / (float)4 * (float)16));
         var11 = this.particleIcon.getInterpolatedV((double)((this.particleTextureJitterY + 1.0F) / (float)4 * (float)16));
      }

      float var13 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)par2 - interpPosX);
      float var14 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)par2 - interpPosY);
      float var15 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)par2 - interpPosZ);
      par1.setColorOpaque_F(this.particleRed, this.particleGreen, this.particleBlue);
      par1.addVertexWithUV(
         (double)(var13 - par3 * var12 - par6 * var12),
         (double)(var14 - par4 * var12),
         (double)(var15 - par5 * var12 - par7 * var12),
         (double)var8,
         (double)var11
      );
      par1.addVertexWithUV(
         (double)(var13 - par3 * var12 + par6 * var12),
         (double)(var14 + par4 * var12),
         (double)(var15 - par5 * var12 + par7 * var12),
         (double)var8,
         (double)var10
      );
      par1.addVertexWithUV(
         (double)(var13 + par3 * var12 + par6 * var12),
         (double)(var14 + par4 * var12),
         (double)(var15 + par5 * var12 + par7 * var12),
         (double)var9,
         (double)var10
      );
      par1.addVertexWithUV(
         (double)(var13 + par3 * var12 - par6 * var12),
         (double)(var14 - par4 * var12),
         (double)(var15 + par5 * var12 - par7 * var12),
         (double)var9,
         (double)var11
      );
   }
}
