package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import java.util.Random;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderLightningBolt extends Render {
   public void doRender(EntityLightningBolt par1, double par2, double par3, double par4, float par5, float par6) {
      Tessellator var10 = Tessellator.instance;
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      HudCache.glBlendFunc(770, 1);
      double[] var11 = new double[8];
      double[] var12 = new double[8];
      double var13 = 0.0;
      double var15 = 0.0;
      Random var17 = new Random(par1.boltVertex);

      for (int var18 = 7; var18 >= 0; var18--) {
         var11[var18] = var13;
         var12[var18] = var15;
         var13 += (double)(var17.nextInt(11) - 5);
         var15 += (double)(var17.nextInt(11) - 5);
      }

      for (int var46 = 0; var46 < 4; var46++) {
         Random var19 = new Random(par1.boltVertex);

         for (int var20 = 0; var20 < 3; var20++) {
            int var21 = 7;
            int var22 = 0;
            if (var20 > 0) {
               var21 = 7 - var20;
            }

            if (var20 > 0) {
               var22 = var21 - 2;
            }

            double var23 = var11[var21] - var13;
            double var25 = var12[var21] - var15;

            for (int var27 = var21; var27 >= var22; var27--) {
               double var28 = var23;
               double var30 = var25;
               if (var20 == 0) {
                  var23 += (double)(var19.nextInt(11) - 5);
                  var25 += (double)(var19.nextInt(11) - 5);
               } else {
                  var23 += (double)(var19.nextInt(31) - 15);
                  var25 += (double)(var19.nextInt(31) - 15);
               }

               var10.startDrawing(5);
               float var32 = 0.85057473F * 0.5878378F;
               var10.setColorRGBA_F(1.8723404F * 0.4806818F * var32, 1.6086956F * 0.55945945F * var32, 1.0F * var32, 0.2783505F * 1.0777779F);
               double var33 = 0.10120482073066926 * 0.9880952F + (double)var46 * 0.046938776195372026 * 4.2608695F;
               if (var20 == 0) {
                  var33 *= (double)var27 * 0.0324324332683778 * 3.0833333F + 1.0;
               }

               double var35 = 0.033333335F * 2.999999843537816 + (double)var46 * 1.8571428F * 0.1076923106549055;
               if (var20 == 0) {
                  var35 *= (double)(var27 - 1) * 0.03766233859526247 * 2.6551723F + 1.0;
               }

               for (int var37 = 0; var37 < 5; var37++) {
                  double var38 = par2 + 1.2054795F * 0.4147727098546868 - var33;
                  double var40 = par4 + 0.49056605F * 1.0192307540430474 - var33;
                  if (var37 == 1 || var37 == 2) {
                     var38 += var33 * (double)2;
                  }

                  if (var37 == 2 || var37 == 3) {
                     var40 += var33 * (double)2;
                  }

                  double var42 = par2 + 0.09574467890831402 * 5.2222223F - var35;
                  double var44 = par4 + 0.12790697390740474 * 3.909091F - var35;
                  if (var37 == 1 || var37 == 2) {
                     var42 += var35 * (double)2;
                  }

                  if (var37 == 2 || var37 == 3) {
                     var44 += var35 * (double)2;
                  }

                  var10.addVertex(var42 + var23, par3 + (double)(var27 * 16), var44 + var25);
                  var10.addVertex(var38 + var28, par3 + (double)((var27 + 1) * 16), var40 + var30);
               }

               var10.draw();
            }
         }
      }

      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
   }

   public ResourceLocation getEntityTexture(EntityLightningBolt par1) {
      return null;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityLightningBolt)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityLightningBolt)par1, par2, par3, par4, par5, par6);
   }
}
