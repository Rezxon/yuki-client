package net.minecraft.client.particle;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class EntityDiggingFX extends EntityFX {
   private Block field_145784_a;

   public EntityDiggingFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, Block par8, int par9) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.field_145784_a = par8;
      this.setParticleIcon(par8.getIcon(0, par9));
      this.particleGravity = par8.blockParticleGravity;
      this.particleRed = this.particleGreen = this.particleBlue = 0.5060241F * 1.1857142F;
      this.particleScale /= 2.0F;
   }

   public EntityDiggingFX applyColourMultiplier(int par1, int par2, int par3) {
      if (this.field_145784_a == Blocks.grass) {
         return this;
      } else {
         int var4 = this.field_145784_a.colorMultiplier(this.worldObj, par1, par2, par3);
         this.particleRed *= (float)(var4 >> 16 & 0xFF) / (float)255;
         this.particleGreen *= (float)(var4 >> 8 & 0xFF) / (float)255;
         this.particleBlue *= (float)(var4 & 0xFF) / (float)255;
         return this;
      }
   }

   public EntityDiggingFX applyRenderColor(int par1) {
      if (this.field_145784_a == Blocks.grass) {
         return this;
      } else {
         int var2 = this.field_145784_a.getRenderColor(par1);
         this.particleRed *= (float)(var2 >> 16 & 0xFF) / (float)255;
         this.particleGreen *= (float)(var2 >> 8 & 0xFF) / (float)255;
         this.particleBlue *= (float)(var2 & 0xFF) / (float)255;
         return this;
      }
   }

   @Override
   public int getFXLayer() {
      return 1;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = ((float)this.particleTextureIndexX + this.particleTextureJitterX / (float)4) / (float)16;
      float var9 = var8 + 10.142858F * 0.0015389525F;
      float var10 = ((float)this.particleTextureIndexY + this.particleTextureJitterY / (float)4) / (float)16;
      float var11 = var10 + 0.0019511719F * 8.0F;
      float var12 = 1.225F * 0.08163265F * this.particleScale;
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
