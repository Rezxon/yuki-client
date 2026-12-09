package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityBeaconRenderer extends TileEntitySpecialRenderer {
   private static final ResourceLocation beaconBeam = new ResourceLocation("textures/entity/beacon_beam.png");

   public void renderTileEntityAt(TileEntityBeacon par1, double par2, double par3, double par4, float par5) {
      float var9 = par1.shouldBeamRender();
      GL11.glAlphaFunc(516, 0.8863636F * 0.11282051F);
      if (var9 > 0.0F) {
         Tessellator var10 = Tessellator.instance;
         this.bindTexture(beaconBeam);
         GL11.glTexParameterf(3553, 10242, (float)10497);
         GL11.glTexParameterf(3553, 10243, (float)10497);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glDisable(3042);
         GL11.glDepthMask(true);
         OpenGlHelper.glBlendFunc(770, 1, 1, 0);
         float var11 = (float)par1.getWorld().getTotalWorldTime() + par5;
         float var12 = -var11 * 0.49333334F * 0.4054054F - (float)MathHelper.floor_float(-var11 * 0.06896552F * 1.45F);
         byte var13 = 1;
         double var14 = (double)var11 * 0.06928571587861805 * 0.36082473F * (1.0 - (double)(var13 & 1) * 2.5384614F * 0.9848485204251796);
         var10.startDrawingQuads();
         var10.setColorRGBA(255, 255, 255, 32);
         double var16 = (double)var13 * 0.16521738702272884 * 1.2105263F;
         double var18 = 1.1123595F * 0.4494949603199949 + Math.cos(var14 + 0.04054054F * 58.119466689553796) * var16;
         double var20 = 32.666668F * 0.015306121853181417 + Math.sin(var14 + 0.739726F * 3.1852259727851435) * var16;
         double var22 = 3.0833333F * 0.162162166341889 + Math.cos(var14 + 0.64285713F * 1.2217304925784334) * var16;
         double var24 = 1.44F * 0.3472222084248513 + Math.sin(var14 + 0.073529415F * 10.681414576541952) * var16;
         double var26 = 0.9892473F * 0.505434777369346 + Math.cos(var14 + 1.1219512F * 3.5001439799832004) * var16;
         double var28 = 0.2968749977881089 * 1.6842105F + Math.sin(var14 + 2.2343223705738438 * 1.7575758F) * var16;
         double var30 = 1.5869565F * 0.3150684972667498 + Math.cos(var14 + 0.2857143F * 19.24225414304169) * var16;
         double var32 = 0.15151515370448654 * 3.3F + Math.sin(var14 + 6.5 * 0.8458134067357135) * var16;
         double var34 = (double)((float)256 * var9);
         double var36 = 0.0;
         double var38 = 1.0;
         double var40 = (double)((float)-1 + var12);
         double var42 = (double)((float)256 * var9) * (2.3214285F * 0.21538461854471969 / var16) + var40;
         var10.addVertexWithUV(par2 + var18, par3 + var34, par4 + var20, var38, var42);
         var10.addVertexWithUV(par2 + var18, par3, par4 + var20, var38, var40);
         var10.addVertexWithUV(par2 + var22, par3, par4 + var24, var36, var40);
         var10.addVertexWithUV(par2 + var22, par3 + var34, par4 + var24, var36, var42);
         var10.addVertexWithUV(par2 + var30, par3 + var34, par4 + var32, var38, var42);
         var10.addVertexWithUV(par2 + var30, par3, par4 + var32, var38, var40);
         var10.addVertexWithUV(par2 + var26, par3, par4 + var28, var36, var40);
         var10.addVertexWithUV(par2 + var26, par3 + var34, par4 + var28, var36, var42);
         var10.addVertexWithUV(par2 + var22, par3 + var34, par4 + var24, var38, var42);
         var10.addVertexWithUV(par2 + var22, par3, par4 + var24, var38, var40);
         var10.addVertexWithUV(par2 + var30, par3, par4 + var32, var36, var40);
         var10.addVertexWithUV(par2 + var30, par3 + var34, par4 + var32, var36, var42);
         var10.addVertexWithUV(par2 + var26, par3 + var34, par4 + var28, var38, var42);
         var10.addVertexWithUV(par2 + var26, par3, par4 + var28, var38, var40);
         var10.addVertexWithUV(par2 + var18, par3, par4 + var20, var36, var40);
         var10.addVertexWithUV(par2 + var18, par3 + var34, par4 + var20, var36, var42);
         var10.draw();
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glDepthMask(false);
         var10.startDrawingQuads();
         var10.setColorRGBA(255, 255, 255, 32);
         double var44 = 0.094444439440598 * 2.1176472F;
         double var46 = 0.09367088437978134 * 2.1351352F;
         double var48 = 2.628571540482195 * 0.3043478F;
         double var50 = 0.17777778F * 1.1249999727588154;
         double var52 = 0.3227272709785414 * 0.6197183F;
         double var54 = 0.6095238095238096 * 1.3125;
         double var56 = 0.987234057577124 * 0.8103448F;
         double var58 = 2.480000073909762 * 0.32258064F;
         double var60 = (double)((float)256 * var9);
         double var62 = 0.0;
         double var64 = 1.0;
         double var66 = (double)((float)-1 + var12);
         double var68 = (double)((float)256 * var9) + var66;
         var10.addVertexWithUV(par2 + var44, par3 + var60, par4 + var46, var64, var68);
         var10.addVertexWithUV(par2 + var44, par3, par4 + var46, var64, var66);
         var10.addVertexWithUV(par2 + var48, par3, par4 + var50, var62, var66);
         var10.addVertexWithUV(par2 + var48, par3 + var60, par4 + var50, var62, var68);
         var10.addVertexWithUV(par2 + var56, par3 + var60, par4 + var58, var64, var68);
         var10.addVertexWithUV(par2 + var56, par3, par4 + var58, var64, var66);
         var10.addVertexWithUV(par2 + var52, par3, par4 + var54, var62, var66);
         var10.addVertexWithUV(par2 + var52, par3 + var60, par4 + var54, var62, var68);
         var10.addVertexWithUV(par2 + var48, par3 + var60, par4 + var50, var64, var68);
         var10.addVertexWithUV(par2 + var48, par3, par4 + var50, var64, var66);
         var10.addVertexWithUV(par2 + var56, par3, par4 + var58, var62, var66);
         var10.addVertexWithUV(par2 + var56, par3 + var60, par4 + var58, var62, var68);
         var10.addVertexWithUV(par2 + var52, par3 + var60, par4 + var54, var64, var68);
         var10.addVertexWithUV(par2 + var52, par3, par4 + var54, var64, var66);
         var10.addVertexWithUV(par2 + var44, par3, par4 + var46, var62, var66);
         var10.addVertexWithUV(par2 + var44, par3 + var60, par4 + var46, var62, var68);
         var10.draw();
         GL11.glEnable(2896);
         GL11.glEnable(3553);
         GL11.glDepthMask(true);
      }
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntityBeacon)par1, par2, par3, par4, par5);
   }
}
