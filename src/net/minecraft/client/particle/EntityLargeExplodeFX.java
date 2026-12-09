package net.minecraft.client.particle;

import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class EntityLargeExplodeFX extends EntityFX {
   private static final ResourceLocation field_110127_a = new ResourceLocation("textures/entity/explosion.png");
   private int field_70581_a;
   private int field_70584_aq;
   private TextureManager theRenderEngine;
   private float field_70582_as;

   public EntityLargeExplodeFX(TextureManager par1, World par2, double par3, double par4, double par5, double par6, double par7, double par8) {
      super(par2, par3, par4, par5, 0.0, 0.0, 0.0);
      this.theRenderEngine = par1;
      this.field_70584_aq = 6 + this.rand.nextInt(4);
      this.particleRed = this.particleGreen = this.particleBlue = this.rand.nextFloat() * 0.85F * 0.7058824F + 0.06117647F * 6.5384617F;
      this.field_70582_as = 1.0F - (float)par6 * 0.45108697F * 1.1084337F;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      int var8 = (int)(((float)this.field_70581_a + par2) * (float)15 / (float)this.field_70584_aq);
      if (var8 <= 15) {
         this.theRenderEngine.bindTexture(field_110127_a);
         float var9 = (float)(var8 % 4) / (float)4;
         float var10 = var9 + 25.5F * 0.009794118F;
         float var11 = (float)(var8 / 4) / (float)4;
         float var12 = var11 + 0.31547368F * 0.7916667F;
         float var13 = 2.0F * this.field_70582_as;
         float var14 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)par2 - interpPosX);
         float var15 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)par2 - interpPosY);
         float var16 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)par2 - interpPosZ);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(2896);
         RenderHelper.disableStandardItemLighting();
         par1.startDrawingQuads();
         par1.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, 1.0F);
         par1.setNormal(0.0F, 1.0F, 0.0F);
         par1.setBrightness(240);
         par1.addVertexWithUV(
            (double)(var14 - par3 * var13 - par6 * var13),
            (double)(var15 - par4 * var13),
            (double)(var16 - par5 * var13 - par7 * var13),
            (double)var10,
            (double)var12
         );
         par1.addVertexWithUV(
            (double)(var14 - par3 * var13 + par6 * var13),
            (double)(var15 + par4 * var13),
            (double)(var16 - par5 * var13 + par7 * var13),
            (double)var10,
            (double)var11
         );
         par1.addVertexWithUV(
            (double)(var14 + par3 * var13 + par6 * var13),
            (double)(var15 + par4 * var13),
            (double)(var16 + par5 * var13 + par7 * var13),
            (double)var9,
            (double)var11
         );
         par1.addVertexWithUV(
            (double)(var14 + par3 * var13 - par6 * var13),
            (double)(var15 - par4 * var13),
            (double)(var16 + par5 * var13 - par7 * var13),
            (double)var9,
            (double)var12
         );
         par1.draw();
         GL11.glPolygonOffset(0.0F, 0.0F);
         GL11.glEnable(2896);
      }
   }

   @Override
   public int getBrightnessForRender(float par1) {
      return 61680;
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.field_70581_a++;
      if (this.field_70581_a == this.field_70584_aq) {
         this.setDead();
      }
   }

   @Override
   public int getFXLayer() {
      return 3;
   }
}
