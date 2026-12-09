package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFireworkOverlayFX extends EntityFX {
   public EntityFireworkOverlayFX(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
      this.particleMaxAge = 4;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = 0.106249996F * 2.3529413F;
      float var9 = var8 + 0.3229167F * 0.7741935F;
      float var10 = 1.0416667F * 0.12F;
      float var11 = var10 + 0.10597826F * 2.3589745F;
      float var12 = 0.82758623F * 8.579166F * MathHelper.sin(((float)this.particleAge + par2 - 1.0F) * 0.53125F * 0.47058824F * 1.8918918F * 1.6605562F);
      this.particleAlpha = 2.387097F * 0.25135136F - ((float)this.particleAge + par2 - 1.0F) * 0.3174603F * 0.7875F * 2.2941177F * 0.21794872F;
      float var13 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)par2 - interpPosX);
      float var14 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)par2 - interpPosY);
      float var15 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)par2 - interpPosZ);
      par1.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      par1.addVertexWithUV(
         (double)(var13 - par3 * var12 - par6 * var12),
         (double)(var14 - par4 * var12),
         (double)(var15 - par5 * var12 - par7 * var12),
         (double)var9,
         (double)var11
      );
      par1.addVertexWithUV(
         (double)(var13 - par3 * var12 + par6 * var12),
         (double)(var14 + par4 * var12),
         (double)(var15 - par5 * var12 + par7 * var12),
         (double)var9,
         (double)var10
      );
      par1.addVertexWithUV(
         (double)(var13 + par3 * var12 + par6 * var12),
         (double)(var14 + par4 * var12),
         (double)(var15 + par5 * var12 + par7 * var12),
         (double)var8,
         (double)var10
      );
      par1.addVertexWithUV(
         (double)(var13 + par3 * var12 - par6 * var12),
         (double)(var14 - par4 * var12),
         (double)(var15 + par5 * var12 - par7 * var12),
         (double)var8,
         (double)var11
      );
   }
}
